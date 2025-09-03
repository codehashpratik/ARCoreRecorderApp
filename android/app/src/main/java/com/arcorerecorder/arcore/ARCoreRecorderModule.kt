package com.arcorerecorder.arcore

import com.facebook.react.bridge.*
import com.facebook.react.uimanager.UIManagerModule

class ARCoreRecorderModule(private val reactContext: ReactApplicationContext)
  : ReactContextBaseJavaModule(reactContext) {
  override fun getName() = "ARCoreRecorderModule"

  @ReactMethod
  fun startRecording(viewTag: Int, promise: Promise) {
    val uiManager = reactContext.getNativeModule(UIManagerModule::class.java)
    uiManager?.addUIBlock { mgr ->
      val view = mgr.resolveView(viewTag)
      if (view is ARCoreRecorderView) {
        try {
          view.startRecording()
          promise.resolve(true)
        } catch (e: Exception) {
          promise.reject("E_START", e)
        }
      } else promise.reject("E_VIEW", "Not ARCore view")
    }
  }

  @ReactMethod
  fun stopRecording(viewTag: Int, promise: Promise) {
    val uiManager = reactContext.getNativeModule(UIManagerModule::class.java)
    uiManager?.addUIBlock { mgr ->
      val view = mgr.resolveView(viewTag)
      if (view is ARCoreRecorderView) {
        promise.resolve(view.stopRecording())
      } else promise.reject("E_VIEW", "Not ARCore view")
    }
  }

  @ReactMethod
  fun getIntrinsics(viewTag: Int, promise: Promise) {
    val uiManager = reactContext.getNativeModule(UIManagerModule::class.java)
    uiManager?.addUIBlock { mgr ->
      val view = mgr.resolveView(viewTag)
      if (view is ARCoreRecorderView) {
        promise.resolve(Arguments.makeNativeMap(view.getIntrinsics()))
      } else promise.reject("E_VIEW", "Not ARCore view")
    }
  }
}
