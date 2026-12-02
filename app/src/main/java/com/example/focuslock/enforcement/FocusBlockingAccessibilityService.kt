package com.example.focuslock.enforcement

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.example.focuslock.domain.usecase.GetActiveBlockedPackagesUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FocusBlockingAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var getActiveBlockedPackages: GetActiveBlockedPackagesUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeJob: Job? = null
    private var lastBlockedPackage: String? = null
    private var lastBlockedAt: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val openedPackage = event?.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return
        // self-locking protection
        if (openedPackage == packageName) return

        activeJob?.cancel()
        activeJob = serviceScope.launch {
            val blockedPackages = getActiveBlockedPackages()
            if (openedPackage !in blockedPackages) return@launch

            val now = SystemClock.uptimeMillis()
            if (openedPackage == lastBlockedPackage && now - lastBlockedAt < BLOCK_DEBOUNCE_MS) {
                return@launch
            }
            lastBlockedPackage = openedPackage
            lastBlockedAt = now
            // shows the blocking screen in its own task, directly on top of the blocked app
            // do not send HOME first: it raced with this start and could leave the blocker
            // in the FocusLock task instead of showing it immediately
            startActivity(
                Intent(this@FocusBlockingAccessibilityService, BlockedAppActivity::class.java)
                    .putExtra(BlockedAppActivity.EXTRA_BLOCKED_PACKAGE, openedPackage)
                    .putExtra(BlockedAppActivity.EXTRA_BLOCKED_APP_NAME, getAppLabel(openedPackage))
                    .addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
                    ),
            )
        }
    }

    private fun getAppLabel(packageName: String): String = try {
        val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(applicationInfo).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        packageName
    }

    override fun onInterrupt() {
        activeJob?.cancel()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val BLOCK_DEBOUNCE_MS = 1_500L
    }
}
