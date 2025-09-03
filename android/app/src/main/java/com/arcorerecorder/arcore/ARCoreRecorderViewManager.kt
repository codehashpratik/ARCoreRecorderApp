package com.arcorerecorder.arcore

import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext

class ARCoreRecorderViewManager : SimpleViewManager<ARCoreRecorderView>() {
    override fun getName() = "ARCoreRecorderView"
    override fun createViewInstance(ctx: ThemedReactContext) = ARCoreRecorderView(ctx)
}
