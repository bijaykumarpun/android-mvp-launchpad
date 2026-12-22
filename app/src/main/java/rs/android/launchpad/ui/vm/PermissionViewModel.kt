package rs.android.launchpad.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor(
) : ViewModel() {
    private val _hasRequiredPermission: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val hasRequiredPermission: StateFlow<Boolean> = _hasRequiredPermission

    fun refreshPermissionState(context: Context) {
        _hasRequiredPermission.value = checkHasRequiredPermissionImpl(context)
    }

    private fun checkHasRequiredPermissionImpl(context: Context): Boolean {
        // Check if permission exists
        return false
    }

    fun onGrantPermissionTapped(){
        _hasRequiredPermission.value= true
    }
}