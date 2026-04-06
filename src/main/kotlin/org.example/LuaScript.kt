package org.example

import org.luaj.vm2.Globals
import org.luaj.vm2.LuaError
import org.luaj.vm2.LuaValue
import org.luaj.vm2.Varargs
import org.luaj.vm2.lib.VarArgFunction
import org.luaj.vm2.lib.jse.JsePlatform
import org.luaj.vm2.lib.jse.LuajavaLib
import java.util.Collections
import java.util.Stack
import java.util.concurrent.ConcurrentHashMap

class LuaScript(val scriptName: String, private val luaManager: LuaManager) {
    private val loadingStack = Stack<String>()
    private val systemModuleCache = ConcurrentHashMap<String, LuaValue>()
    // Локальный граф зависимостей для этого конкретного экземпляра скрипта
    // Ключ: имя файла, Значение: список имен, которые этот файл запросил через require
    val localDependencyGraph = ConcurrentHashMap<String, MutableSet<String>>()
    private var djlLibrary: DJLLuaTrainer? = null
    var scriptGlobals: Globals = JsePlatform.standardGlobals()

    init {
        // Register standard libraries
        scriptGlobals.load(LuajavaLib())

        registerRequireFunction()
    }

    private fun registerRequireFunction() {
        scriptGlobals.set("require", object : VarArgFunction() {
            override fun invoke(args: Varargs): Varargs {
                val moduleName = args.arg(1).checkjstring()

                // 1. Определяем "родителя" (кто вызвал require)
                val caller = if (loadingStack.isEmpty()) scriptName else loadingStack.peek()

                // 2. Записываем связь в локальное дерево этого объекта LuaScript
                localDependencyGraph.getOrPut(caller) {
                    Collections.synchronizedSet(LinkedHashSet<String>())
                }.add(moduleName)

                // 3. Загружаем и выполняем (без кэша)
                return requireModule(moduleName)
            }
        })

        scriptGlobals.set("print", object : VarArgFunction() {
            override fun invoke(args: Varargs): Varargs {
                val message = StringBuilder()

                // Обрабатываем все переданные аргументы
                for (i in 1..args.narg()) {
                    if (i > 1) message.append(" ")
                    message.append(args.arg(i).tojstring())
                }
                val messageStr = message.toString()
                Main.LOGGER.info(messageStr)
                return NIL
            }
        })
    }

    private fun getSystemModule(name: String): LuaValue? {
        systemModuleCache[name.lowercase()]?.let { return it }

        val module: LuaValue = when (name.lowercase()) {
            "djl", -> {
                if (djlLibrary == null) djlLibrary = DJLLuaTrainer()
                // DJL требует вызова call для регистрации функций в таблице
                djlLibrary!!
                //scriptGlobals.get("djl")
            }
            "threads", -> {
                ThreadLib()
            }
            else -> return null
        }

        systemModuleCache[name.lowercase()] = module
        return module
    }

    fun requireModule(moduleName: String): LuaValue {
        val systemModule = getSystemModule(moduleName)
        if (systemModule != null) {
            return systemModule
        }

        val moduleFile = LuaManager.findModuleFile(moduleName)
            ?: throw LuaError("module '$moduleName' not found")

        try {
            // Добавляем в стек перед выполнением
            loadingStack.push(moduleName)

            // Загружаем код из файла
            val chunk = LuaManager.loadChunk(moduleFile, moduleName, scriptGlobals)

            // Выполняем. Результат не сохраняем в кэш, просто возвращаем
            val result = chunk.call()
            return result

        } catch (e: Exception) {
            throw LuaError("error loading module '$moduleName': ${e.message}")
        } finally {
            // Обязательно убираем из стека после завершения
            if (!loadingStack.isEmpty() && loadingStack.peek() == moduleName) {
                loadingStack.pop()
            }
        }
    }
}