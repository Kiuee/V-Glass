package com.moji.liquidglass.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.moji.liquidglass.config.ModuleConfig
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * 模块功能配置的 UI 侧控制器：本地即时生效 + 后台写 LSPosed 远程配置。
 * 服务绑定状态变化时自动重读（首次绑定前读到的是默认值）。
 *
 * 管理器的主页/应用页与应用页之外的二级页面分别位于不同 Activity：控制器必须是进程级
 * 单例，所有页面共享同一份快照，否则应用页会拿旧快照整份提交，覆盖样式页刚改的参数。
 * 远程写入为整份 JSON，故用单写锁串行化并始终写“当前最新快照”，防止旧提交后落盘。
 */
class ConfigController private constructor(
    private val scope: CoroutineScope,
) {
    var config: ModuleConfig by mutableStateOf(ServiceBridge.readConfig())
        private set

    /** 乐观更新本地状态，再异步落远程配置。 */
    fun commit(next: ModuleConfig) {
        config = next
        pendingWrites.incrementAndGet()
        scope.launch {
            try {
                // 锁内读取当前快照：写入排队期间的新提交会随后续协程落盘，旧快照永不覆盖新值
                writeLock.withLock { ServiceBridge.putConfig(config) }
            } finally {
                pendingWrites.decrementAndGet()
            }
        }
    }

    /** 绑定状态变化时重读；有未落盘的本地修改时跳过，避免旧远程值覆盖新状态。 */
    fun refresh() {
        if (pendingWrites.get() > 0) return
        config = ServiceBridge.readConfig()
    }

    companion object {
        private val appScope = CoroutineScope(Dispatchers.IO)
        private val writeLock = Mutex()
        private val pendingWrites = AtomicInteger(0)

        /** 进程级唯一实例：所有 Activity/页面共享同一份配置快照。 */
        private val shared = ConfigController(appScope)

        @Composable
        fun remember(): ConfigController {
            DisposableEffect(ServiceBridge.bound) {
                shared.refresh()
                onDispose { }
            }
            return shared
        }
    }
}
