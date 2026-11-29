#!/usr/bin/env python3
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
shared = root / "common/src/main/java"
assert shared.is_dir(), "Missing common Java source tree"
assert list(shared.rglob("*.java")), "No shared Java sources"
for path in shared.rglob("*.java"):
    assert not re.search(r"net\.(?:fabricmc|neoforged)\.", path.read_text()), path
for file in ["fabric/src/main/resources/fabric.mod.json",
             "neoforge/src/main/resources/META-INF/neoforge.mods.toml"]:
    assert (root / file).is_file(), file
import json
import tomllib
common_resources = root / "common/src/main/resources"
fabric_manifest = json.loads((root / "fabric/src/main/resources/fabric.mod.json").read_text())
neo_manifest = tomllib.loads((root / "neoforge/src/main/resources/META-INF/neoforge.mods.toml").read_text())
assert fabric_manifest["id"] == neo_manifest["mods"][0]["modId"] == "cobblemondaycare"
for cfg in ("cobblemondaycare.world.mixins.json", "cobblemondaycare.client.mixins.json"):
    assert (common_resources / cfg).is_file(), cfg
    assert cfg in [row["config"] for row in neo_manifest["mixins"]], cfg
for loader in ("fabric", "neoforge"):
    java = root / loader / "src/main/java/bat/cobblemondaycare"
    for role in ("CobblemonDaycare", "platform/PlatformEvents", "platform/PlatformInventory",
                 "network/PlatformNetwork", "client/PlatformClientNetwork"):
        assert (java / (role + ".java")).is_file(), (loader, role)
print("Loader layout, shared assets, mixin paths and entrypoints verified.")
