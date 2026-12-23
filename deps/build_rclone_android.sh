diff --git a/root/copilot-worktrees/OpenMinis/deps/build_rclone_android.sh b/root/copilot-worktrees/OpenMinis/deps/build_rclone_android.sh
index 0000000..0000000 100644
--- a/root/copilot-worktrees/OpenMinis/deps/build_rclone_android.sh
+++ b/root/copilot-worktrees/OpenMinis/deps/build_rclone_android.sh
@@ -60,6 +60,7 @@
 
 mkdir -p "$ANDROID_LIBS"
 cp "$BUILD/rclone.aar" "$ANDROID_LIBS/rclone.aar"
+test -s "$ANDROID_LIBS/rclone.aar"
 
 echo "==> $BUILD/rclone.aar"
 du -sh "$BUILD/rclone.aar" | awk '{print "    size:", $1}'
