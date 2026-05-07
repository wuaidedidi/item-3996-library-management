#!/usr/bin/env python3
"""打包项目为 zip，排除不需要的文件"""

import os
import zipfile

PROJECT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_NAME = os.path.basename(PROJECT_DIR)
OUTPUT_DIR = os.path.join(os.path.dirname(PROJECT_DIR), "交付产物")
OUTPUT_ZIP = os.path.join(OUTPUT_DIR, f"{PROJECT_NAME}.zip")

EXCLUDE_DIRS = {
    "node_modules",
    ".git",
    ".vscode",
    ".idea",
    ".windsurf",
    ".agent",
    ".omc",
    ".playwright-mcp",
    "venv",
    ".venv",
    "docs",
    "target",
    "__pycache__",
    ".gradle",
    "dist",
}

EXCLUDE_FILES = {
    "result.md",
    "rule.md",
    "pack.py",
    "nul",
    "CLAUDE.md",
    "项目轨迹.md",
    "轨迹.md",
    ".DS_Store",
    "Thumbs.db",
    "desktop.ini",
}

EXCLUDE_EXTENSIONS = {
    ".log",
    ".iml",
}


def should_exclude(rel_path):
    parts = rel_path.replace("\\", "/").split("/")
    for part in parts:
        if part in EXCLUDE_DIRS:
            return True
    filename = os.path.basename(rel_path)
    if filename in EXCLUDE_FILES:
        return True
    _, ext = os.path.splitext(filename)
    if ext in EXCLUDE_EXTENSIONS:
        return True
    return False


def main():
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    file_count = 0
    with zipfile.ZipFile(OUTPUT_ZIP, "w", zipfile.ZIP_DEFLATED) as zf:
        for root, dirs, files in os.walk(PROJECT_DIR):
            # Skip excluded directories in-place
            dirs[:] = [d for d in dirs if d not in EXCLUDE_DIRS]

            for f in files:
                full_path = os.path.join(root, f)
                rel_path = os.path.relpath(full_path, os.path.dirname(PROJECT_DIR))

                if should_exclude(rel_path):
                    continue

                zf.write(full_path, rel_path)
                file_count += 1

    size_kb = os.path.getsize(OUTPUT_ZIP) / 1024
    print(f"✅ 打包完成: {OUTPUT_ZIP}")
    print(f"   文件数: {file_count}")
    print(f"   大小: {size_kb:.1f} KB")


if __name__ == "__main__":
    main()
