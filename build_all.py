import os
import sys
import subprocess
import shutil
from pathlib import Path

HELPER_DIR = Path(r"C:\Projects\ai_helper")
if HELPER_DIR.exists() and str(HELPER_DIR) not in sys.path:
    sys.path.insert(0, str(HELPER_DIR))

try:
    from jar_builder import find_java_home, find_gradle_exe
except ImportError:
    find_java_home = lambda: None
    find_gradle_exe = lambda: "gradle"

ROOT = Path(__file__).parent.resolve()
DIST_DIR = ROOT / "dist"

def build_all():
    DIST_DIR.mkdir(parents=True, exist_ok=True)
    plugins = sorted([
        p for p in ROOT.iterdir()
        if p.is_dir() and p.name.startswith("Twilight")
    ])

    if not plugins:
        print("Плагины Twilight* не найдены.")
        return

    env = os.environ.copy()
    java_home = find_java_home()
    if java_home:
        env["JAVA_HOME"] = java_home
        env["PATH"] = f"{java_home}\\bin;{env.get('PATH', '')}"
        print(f"JAVA_HOME: {java_home}")

    gradle_bin = find_gradle_exe()
    print(f"Gradle: {gradle_bin}")
    print(f"Найдено плагинов для сборки: {len(plugins)}")
    results = []

    for plugin_dir in plugins:
        print(f"\n=== Сборка {plugin_dir.name} ===")
        gradlew_bat = plugin_dir / "gradlew.bat"
        pom_xml = plugin_dir / "pom.xml"

        if gradlew_bat.exists():
            cmd = ["cmd.exe", "/c", str(gradlew_bat), "build", "--no-daemon"]
        elif (plugin_dir / "build.gradle").exists() or (plugin_dir / "build.gradle.kts").exists():
            cmd = ["cmd.exe", "/c", gradle_bin, "build", "--no-daemon"]
        elif pom_xml.exists():
            cmd = ["cmd.exe", "/c", "mvn", "clean", "package", "-DskipTests"]
        else:
            print(f"[SKIP] Система сборки не найдена в {plugin_dir.name}")
            results.append((plugin_dir.name, "SKIPPED"))
            continue

        proc = subprocess.run(cmd, cwd=str(plugin_dir), env=env)
        if proc.returncode != 0:
            print(f"[FAIL] Ошибка сборки {plugin_dir.name}")
            results.append((plugin_dir.name, "FAILED"))
            continue

        jars = []
        libs_dir = plugin_dir / "build" / "libs"
        target_dir = plugin_dir / "target"

        if libs_dir.exists():
            jars.extend([
                j for j in libs_dir.glob("*.jar")
                if not any(s in j.name for s in ("-sources", "-javadoc", "-plain", "original-"))
            ])
        if target_dir.exists():
            jars.extend([
                j for j in target_dir.glob("*.jar")
                if not any(s in j.name for s in ("-sources", "-javadoc", "original-"))
            ])

        if jars:
            for jar in jars:
                shutil.copy2(jar, DIST_DIR / jar.name)
                print(f"[OK] Скопирован артефакт: {jar.name}")
            results.append((plugin_dir.name, "SUCCESS"))
        else:
            print(f"[WARN] JAR-файл не найден после сборки {plugin_dir.name}")
            results.append((plugin_dir.name, "NO_JAR"))

    print("\n=== ИТОГИ СБОРКИ ===")
    for name, status in results:
        print(f" - {name}: {status}")
    print(f"Готовые плагины сохранены в: {DIST_DIR}")

if __name__ == "__main__":
    build_all()
