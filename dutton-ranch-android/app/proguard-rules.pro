# Room genere des classes accessibles par reflexion pour les migrations.
-keep class com.ranchcode.app.data.local.** { *; }

# WorkManager instancie les Workers par reflexion.
-keep class com.ranchcode.app.work.** { *; }
