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

fail() { echo "$1"; exit 1; }

[ -f /imports/signing.p12 ] && export SIGNING_KEY=/imports/signing.p12

if [ "$1" = key ]; then
  [ -f /imports/signing.p12 ] && { echo "A key already exists"; exit 0; }
  if [ -f /imports/signing.p12.off ]; then
    mv /imports/signing.p12.off /imports/signing.p12
    echo "Your earlier private key is active again"; exit 0
  fi
  keytool -genkeypair -keystore /imports/signing.p12 -storetype PKCS12 \
    -storepass droidforge -keypass droidforge -alias update \
    -keyalg RSA -keysize 2048 -validity 10000 -dname CN=DroidForge
  exit 0
fi

if [ "$1" = clean ]; then
  rm -rf /root/.gradle/caches
  exit 0
fi

if [ "$1" = setup ]; then
  rm -rf $JAVA_HOME; mkdir -p $JAVA_HOME /tmp
  tar -xzf /imports/jdk.tar.gz -C $JAVA_HOME --strip-components=1
  $JAVA_HOME/bin/java -version 2>&1 | grep -q 'version "17' || fail DF_JDK
  unpack /imports/gradle.zip /opt/gradle
  unpack /imports/platform.zip $ANDROID_HOME/platforms/android-35
  unpack /imports/build-tools.zip $BT
  [ -f $ANDROID_HOME/platforms/android-35/android.jar ] || fail DF_PLATFORM
  [ -f $BT/lib/d8.jar ] || fail DF_BUILDTOOLS
  rm -rf /tmp/arm; mkdir /tmp/arm; (cd /tmp/arm && jar xf /imports/arm-tools.zip)
  [ -n "$(find /tmp/arm -name aapt2)" ] || fail DF_ARM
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
  gradle --version | grep -q 'Gradle 8\.9' || fail DF_GRADLE
else
  rm -rf /root/project /imports/out.apk; mkdir /root/project
  cd /root/project
  jar xf /imports/project.zip
  # the project may be zipped inside an extra folder
  S=$(find . -name 'settings.gradle*' | awk -F/ '{print NF" "$0}' | sort -n | head -n1 | cut -d' ' -f2-)
  [ -n "$S" ] || fail DF_SETTINGS
  cd "$(dirname "$S")"
  echo "sdk.dir=$ANDROID_HOME" > local.properties
  if [ "$1" = build-mirrors ]; then
    # adds mirrors in front, without editing the project
    cat > /root/mirrors.gradle <<'G'
beforeSettings { s ->
    def add = { repos, names -> names.each { n ->
        repos.maven { url = "https://maven.aliyun.com/repository/$n" } } }
    add(s.pluginManagement.repositories, ['google', 'public', 'gradle-plugin'])
    add(s.dependencyResolutionManagement.repositories, ['google', 'public'])
}
G
    set -- --init-script /root/mirrors.gradle
  else
    set --
  fi
  gradle assembleDebug --no-daemon --console=plain "$@"
  cp "$(find . -name '*-debug.apk' | head -n1)" /imports/out.apk
fi
