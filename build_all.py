import subprocess
import shutil
from pathlib import Path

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

    print(f"Найдено плагинов для сборки: {len(plugins)}")
    results = []

    for plugin_dir in plugins:
        print(f"\n=== Сборка {plugin_dir.name} ===")
        gradlew_bat = plugin_dir / "gradlew.bat"
        pom_xml = plugin_dir / "pom.xml"

        if gradlew_bat.exists():
            cmd = [str(gradlew_bat), "build", "--no-daemon"]
        elif (plugin_dir / "build.gradle").exists() or (plugin_dir / "build.gradle.kts").exists():
            cmd = ["gradle", "build", "--no-daemon"]
        elif pom_xml.exists():
            cmd = ["mvn", "clean", "package", "-DskipTests"]
        else:
            print(f"[SKIP] Система сборки не найдена в {plugin_dir.name}")
            results.append((plugin_dir.name, "SKIPPED"))
            continue

        proc = subprocess.run(cmd, cwd=str(plugin_dir), shell=True)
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
