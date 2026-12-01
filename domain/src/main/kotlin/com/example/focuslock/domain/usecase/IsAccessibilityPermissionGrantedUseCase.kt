package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.AccessibilityPermissionRepository
import javax.inject.Inject

class IsAccessibilityPermissionGrantedUseCase @Inject constructor(
    private val repository: AccessibilityPermissionRepository,
) {
    operator fun invoke(): Boolean = repository.isAccessibilityServiceEnabled()
}
