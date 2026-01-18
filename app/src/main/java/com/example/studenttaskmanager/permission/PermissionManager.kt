package com.example.studenttaskmanager.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.os.Build
import com.example.studenttaskmanager.util.Constants.RC_ALL_PERMISSIONS
import com.example.studenttaskmanager.util.Constants.RC_CAMERA_AND_NOTIFICATIONS
import com.example.studenttaskmanager.util.Constants.RC_CAMERA_ONLY
import com.example.studenttaskmanager.util.Constants.RC_GALLERY_ONLY
import com.example.studenttaskmanager.util.Constants.RC_NOTIFICATIONS_ONLY
import pub.devrel.easypermissions.EasyPermissions


class PermissionManager(private val context: Context) {

    companion object {
        fun getRequiredPermissions(): Array<String> {
            return buildList {
                add(Manifest.permission.CAMERA)
                add(Manifest.permission.INTERNET)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                    add(Manifest.permission.READ_MEDIA_IMAGES)
                } else {
                    add(Manifest.permission.READ_EXTERNAL_STORAGE)
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(Manifest.permission.SCHEDULE_EXACT_ALARM)
                }
            }.toTypedArray()
        }


        fun getCriticalPermissions(): Array<String> {
            return buildList {
                add(Manifest.permission.CAMERA)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }.toTypedArray()
        }
    }


    fun hasAllPermissions(): Boolean {
        return EasyPermissions.hasPermissions(context, *getRequiredPermissions())
    }


    fun hasCriticalPermissions(): Boolean {
        return EasyPermissions.hasPermissions(context, *getCriticalPermissions())
    }


    fun hasCameraPermission(): Boolean {
        return EasyPermissions.hasPermissions(context, Manifest.permission.CAMERA)
    }

    fun hasGalleryPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return EasyPermissions.hasPermissions(context, permission)
    }


    fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }
        return EasyPermissions.hasPermissions(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }


    fun hasInternetPermission(): Boolean {
        return true
    }


    fun requestAllPermissions(host: Activity) {
        if (!hasAllPermissions()) {
            EasyPermissions.requestPermissions(
                host,
                "Cette application nécessite l'accès à la caméra, la galerie et les notifications pour fonctionner correctement.",
                RC_ALL_PERMISSIONS,
                *getRequiredPermissions()
            )
        }
    }


    fun requestCameraPermission(host: Activity) {
        if (!hasCameraPermission()) {
            EasyPermissions.requestPermissions(
                host,
                "L'accès à la caméra est nécessaire pour prendre des photos de vos tâches.",
                RC_CAMERA_ONLY,
                Manifest.permission.CAMERA
            )
        }
    }

    fun requestGalleryPermission(host: Activity) {
        if (!hasGalleryPermission()) {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
            EasyPermissions.requestPermissions(
                host,
                "L'accès à votre galerie est nécessaire pour choisir une photo pour votre tâche.",
                RC_GALLERY_ONLY,
                permission
            )
        }
    }


    fun requestNotificationPermission(host: Activity) {
        if (!hasNotificationPermission()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                EasyPermissions.requestPermissions(
                    host,
                    "Les notifications sont nécessaires pour vous rappeler vos tâches importantes.",
                    RC_NOTIFICATIONS_ONLY,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }


    fun requestCriticalPermissions(host: Activity) {
        if (!hasCriticalPermissions()) {
            EasyPermissions.requestPermissions(
                host,
                "Ces permissions sont essentielles pour utiliser l'application:\n" +
                        "• Caméra: Prendre des photos de vos tâches\n" +
                        "• Notifications: Recevoir des rappels",
                RC_CAMERA_AND_NOTIFICATIONS,
                *getCriticalPermissions()
            )
        }
    }


    fun isPermissionPermanentlyDenied(host: Activity, permission: String): Boolean {
        return EasyPermissions.permissionPermanentlyDenied(host, permission)
    }


    fun hasPermanentlyDeniedPermissions(host: Activity): Boolean {
        val missingPermissions = getMissingPermissions()
        return EasyPermissions.somePermissionPermanentlyDenied(host, missingPermissions)
    }


    fun getMissingPermissions(): List<String> {
        return getRequiredPermissions().filter { permission ->
            !EasyPermissions.hasPermissions(context, permission)
        }
    }


    fun getMissingPermissionsCount(): Int {
        return getMissingPermissions().size
    }


    fun hasAnyMissingPermissions(): Boolean {
        return !hasAllPermissions()
    }


    fun getMissingPermissionsMessage(): String {
        val missing = getMissingPermissions()
        if (missing.isEmpty()) {
            return "Toutes les permissions sont accordées"
        }

        val permissionNames = missing.map { permission ->
            when (permission) {
                Manifest.permission.CAMERA -> "Caméra"
                Manifest.permission.POST_NOTIFICATIONS -> "Notifications"
                Manifest.permission.SCHEDULE_EXACT_ALARM -> "Alarmes exactes"
                Manifest.permission.INTERNET -> "Internet"
                Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_EXTERNAL_STORAGE -> "Galerie"
                else -> permission
            }
        }

        return "Permissions manquantes: ${permissionNames.joinToString(", ")}"
    }
}
