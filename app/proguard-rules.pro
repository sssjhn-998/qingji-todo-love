# Keep Glance AppWidget, ActionCallbacks, BroadcastReceivers, Love Config, ColorOS Helper, and Room
-keep class com.qingji.todo.widget.** { *; }
-keep class com.qingji.todo.reminder.** { *; }
-keep class com.qingji.todo.data.** { *; }
-keep class com.qingji.todo.love.** { *; }
-keep class com.qingji.todo.oppo.** { *; }
-keep class com.qingji.todo.island.** { *; }
-keep class com.qingji.todo.lockscreen.** { *; }
-keep class com.qingji.todo.ota.** { *; }
-keep class com.qingji.todo.tile.** { *; }
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidget {
    public <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>();
}
