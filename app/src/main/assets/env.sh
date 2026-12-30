set -e
export JAVA_HOME=/opt/jdk ANDROID_HOME=/opt/sdk
export PATH=$JAVA_HOME/bin:/opt/gradle/bin:$PATH
BT=$ANDROID_HOME/build-tools/34.0.0

# unzip a zip that holds one top folder into a chosen directory
unpack() {
  rm -rf /tmp/u "$2"; mkdir -p /tmp/u "$(dirname "$2")"
  (cd /tmp/u && jar xf "$1")
  mv /tmp/u/* "$2"
}

if [ "$1" = setup ]; then
  rm -rf $JAVA_HOME; mkdir -p $JAVA_HOME /tmp
  tar -xzf /imports/jdk.tar.gz -C $JAVA_HOME --strip-components=1
  unpack /imports/gradle.zip /opt/gradle
  unpack /imports/platform.zip $ANDROID_HOME/platforms/android-35
  unpack /imports/build-tools.zip $BT
  rm -rf /tmp/arm; mkdir /tmp/arm; (cd /tmp/arm && jar xf /imports/arm-tools.zip)
  [ -n "$(find /tmp/arm -name aapt2)" ] || { echo "arm-tools.zip: aapt2 not found"; exit 1; }
  cp "$(dirname "$(find /tmp/arm -name aapt2 | head -n1)")"/* $BT/
  chmod -R +x $BT /opt/gradle/bin
  mkdir -p /root/.gradle
  cat > /root/.gradle/gradle.properties <<P
android.aapt2FromMavenOverride=$BT/aapt2
org.gradle.jvmargs=-Xmx1536m
org.gradle.daemon=false
org.gradle.vfs.watch=false
P
  $BT/aapt2 version
  gradle --version
  gradle --version | grep -q 'Gradle 8\.9' || { echo 'Use gradle-8.9-bin.zip'; exit 1; }
else
  rm -rf /root/project /imports/out.apk; mkdir /root/project
  cd /root/project
  jar xf /imports/project.zip
  echo "sdk.dir=$ANDROID_HOME" > local.properties
  gradle assembleDebug --no-daemon --console=plain
  cp "$(find . -name '*-debug.apk' | head -n1)" /imports/out.apk
fi
