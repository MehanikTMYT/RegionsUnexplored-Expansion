#!/usr/bin/env python3
"""Rebuild the data/assets port from the supplied local upstream snapshots."""
from pathlib import Path
import json,copy,shutil,hashlib
ROOT=Path(__file__).resolve().parents[1]
REF=Path("/root/home/scratch/ru-expansion")
OUT=ROOT/"src/main/resources"
def load(p):return json.loads(p.read_text())
def save(rel,d):
 p=OUT/rel;p.parent.mkdir(parents=True,exist_ok=True)
 p.write_text(json.dumps(d,ensure_ascii=False,indent=2)+"\n")
ownblocks={"medium_grass","sandy_grass","stone_bud","small_desert_shrub","dead_steppe_shrub"}
legacytypes={"shrub","fallen_blob_tree","fallen_snow_tree","pine_tree","fen_cattail","water_cattail","tree_shrub","rock"}
closure=load(ROOT/"port-input/closure.json")
resources={(x["registry"],x["id"]):x["data"] for x in closure}
van=REF/"vanilla-26.1.2/data/minecraft"
oldvan=REF/"vanilla-1.21.1/data/minecraft"
tag_seen=set()
report={"restored_blocks":sorted(ownblocks),"restored_features":sorted(legacytypes),"vanilla_imports":[],"ru_modifier_overrides":[]}
def tag(id):
 if not id.startswith("regions_unexplored:"):return id
 name=id.split(":",1)[1]
 dest="ru_expansion:legacy/"+name
 if name in tag_seen:return dest
 tag_seen.add(name)
 path=REF/"ru-0561/data/regions_unexplored/tags/block"/(name+".json")
 if not path.exists():return id
 data=load(path);values=[]
 for v in data["values"]:
  idv=v if isinstance(v,str) else v["id"]
  if idv.startswith("#"):
   idv="#"+tag(idv[1:])
  else:idv=block(idv)
  # Entries for RU blocks retired outside Expansion's closure remain optional.
  values.append({"id":idv,"required":False})
 save("data/ru_expansion/tags/block/legacy/"+name+".json",{"replace":False,"values":values})
 return dest
def block(id):
 if id.startswith("regions_unexplored:"):
  key=id.split(":",1)[1]
  if key in ownblocks:return "ru_expansion:"+key
  if key=="cactus_flower":return "regions_unexplored:saguaro_cactus_flower"
 return id
pending=list(resources)
def ref(reg,id):
 if not isinstance(id,str):return id
 if id.startswith("ru_expansion:"):return id
 if id.startswith("regions_unexplored:"):
  assert (reg,id) in resources,(reg,id)
  return "ru_expansion:legacy/ru/"+id.split(":",1)[1]
 if id.startswith("minecraft:"):
  key=id.split(":",1)[1]
  if not (van/"worldgen"/reg/(key+".json")).exists():
   k=(reg,id)
   if k not in resources:
    path=oldvan/"worldgen"/reg/(key+".json")
    if not path.exists():path=REF/"vanilla-1.20.1/data/minecraft/worldgen"/reg/(key+".json")
    assert path.exists(),path
    resources[k]=load(path);pending.append(k)
    report["vanilla_imports"].append({"registry":reg,"id":id})
   return "ru_expansion:legacy/minecraft/"+key
 return id
def walk(d,reg):
 if isinstance(d,list):return [walk(v,reg) for v in d]
 if not isinstance(d,dict):return block(d) if isinstance(d,str) else d
 out={}
 for k,v in d.items():
  if k=="type" and v in {"minecraft:random_patch","minecraft:flower","minecraft:carving_mask","regions_unexplored:sakura_foliage_placer","regions_unexplored:willow_foliage_placer","regions_unexplored:chance_willow_trunk_decorator"}:
   out[k]={"minecraft:random_patch":"ru_expansion:random_patch","minecraft:flower":"ru_expansion:random_patch","minecraft:carving_mask":"ru_expansion:carving_mask","regions_unexplored:sakura_foliage_placer":"ru_expansion:sakura","regions_unexplored:willow_foliage_placer":"ru_expansion:willow","regions_unexplored:chance_willow_trunk_decorator":"ru_expansion:chance_willow_trunk"}[v]
  elif k=="feature" and isinstance(v,str):
   out[k]=ref("configured_feature" if "placement" in d else "placed_feature",v)
  elif k in ("default","features") and reg=="configured_feature":
   if isinstance(v,str):out[k]=ref("placed_feature",v)
   elif isinstance(v,list):out[k]=[ref("placed_feature",x) if isinstance(x,str) else walk(x,reg) for x in v]
   else:out[k]=walk(v,reg)
  elif k=="type" and v.startswith("regions_unexplored:") and v.split(":",1)[1] in legacytypes:
   out[k]="ru_expansion:"+v.split(":",1)[1]
  elif k in ("tag","replaceable","dirt") and isinstance(v,str):
   out[k]="#"+tag(v[1:]) if v.startswith("#") else tag(v)
  else:out[k]=walk(v,reg)
 if out.get("type")=="minecraft:disk":
  out["config"]["state_provider"].setdefault("type","minecraft:rule_based_state_provider")
 if out.get("type") in ("minecraft:huge_brown_mushroom","minecraft:huge_red_mushroom"):
  out["config"]["can_place_on"]={"type":"minecraft:matching_block_tag","tag":"minecraft:"+out["type"].split(":")[1]+"_can_place_on"}
 if out.get("type")=="minecraft:tree":
  c=out["config"];dirt=c.pop("dirt_provider",None);force=c.pop("force_dirt",False)
  if dirt:
   c["below_trunk_provider"]=dirt if force else {"type":"minecraft:rule_based_state_provider","rules":[{"if_true":{"type":"minecraft:not","predicate":{"type":"minecraft:matching_block_tag","tag":"minecraft:cannot_replace_below_tree_trunk"}},"then":dirt}]}
 return out
# Seed the original biome feature lists before emitting their dependency closure.
for file in sorted((ROOT/"port-input/biomes").glob("*.json")):
 original=load(file)
 baseline=load(REF/"vanilla-1.20.1/data/minecraft/worldgen/biome"/file.name)
 current=load(van/"worldgen/biome"/file.name)
 # Carry intentional climate/spawn changes while retaining modern vanilla defaults elsewhere.
 for key in ("downfall","temperature","temperature_modifier","has_precipitation","spawn_costs","spawners"):
  if original.get(key)!=baseline.get(key) and key in original:current[key]=copy.deepcopy(original[key])
 for i,oldstep in enumerate(original["features"]):
  # New vanilla additions survive; the old Expansion removals and additions keep their ordering.
  newly_added=[x for x in current["features"][i] if x not in baseline["features"][i] and x not in oldstep]
  current["features"][i]=[ref("placed_feature",x) for x in oldstep]+newly_added
 effects=current.setdefault("effects",{});attrs=current.setdefault("attributes",{})
 for key,value in original["effects"].items():
  if value==baseline["effects"].get(key):continue
  if key in ("sky_color","fog_color","water_fog_color"):
   attrs["minecraft:visual/"+key]="#"+format(value&0xffffff,"06x")
  elif key in ("water_color","grass_color","foliage_color"):
   effects[key]="#"+format(value&0xffffff,"06x")
  elif key=="particle":attrs["minecraft:visual/ambient_particles"]=[{"particle":value["options"],"probability":value["probability"]}]
  else:effects[key]=copy.deepcopy(value)
 save("data/minecraft/worldgen/biome/"+file.name,current)
# Keep the historical modifiers instead of replacing placement densities with new RU defaults.
while pending:
 reg,id=pending.pop(0)
 mapped=ref(reg,id)
 if id.startswith("ru_expansion:"):mapped=id
 elif id.startswith("minecraft:"):mapped="ru_expansion:legacy/minecraft/"+id.split(":",1)[1]
 ns,path=mapped.split(":",1)
 save("data/"+ns+"/worldgen/"+reg+"/"+path+".json",walk(copy.deepcopy(resources[(reg,id)]),reg))
for name in ["replaceable_blocks","tree_grass_replaceables","cattail_can_survive_on","sandy_plant_can_survive_on","stone_plant_can_survive_on"]:
 tag("regions_unexplored:"+name)
# RU's new optional vanilla changes must not layer a second vegetation pass onto Expansion biomes.
affected={"minecraft:"+p.stem for p in (ROOT/"port-input/biomes").glob("*.json")}
mods=REF/"ru/data/regions_unexplored/lithostitched/worldgen_modifier"
for p in sorted(mods.rglob("*.json")):
 d=load(p)
 if d.get("type") not in ("lithostitched:add_features","lithostitched:remove_features"):continue
 biomes=d.get("biomes")
 if isinstance(biomes,str):biomes=[biomes]
 if isinstance(biomes,list) and any(x in affected for x in biomes):
  d["biomes"]=[x for x in biomes if x not in affected]
  rel=p.relative_to(mods).as_posix()
  save("data/regions_unexplored/lithostitched/worldgen_modifier/"+rel,d)
  report["ru_modifier_overrides"].append(rel)
# Keep one acyclic feature order shared with modern vanilla/RU; never change counts.
from graphlib import TopologicalSorter
from collections import defaultdict
report["feature_order_adjustments"]=[]
for step in range(11):
 edges=defaultdict(set)
 def add_sequence(seq,relax=False):
  for x in seq:edges[x]
  for a,b in zip(seq,seq[1:]):
   if a==b:continue
   if relax:
    todo=[b];seen=set()
    while todo:
     x=todo.pop()
     if x in seen:continue
     seen.add(x);todo.extend(edges[x])
    if a in seen:
     report["feature_order_adjustments"].append({"step":step,"before":a,"after":b})
     continue
   edges[a].add(b)
 for folder in (van/"worldgen/biome",REF/"ru/data/regions_unexplored/worldgen/biome"):
  for bp in sorted(folder.glob("*.json")):add_sequence((load(bp)["features"]+[[]]*11)[step])
 # Validate upstream constraints before adding Expansion's historical preferences.
 def order():
  pred={x:set() for x in edges}
  for a,targets in edges.items():
   for b in targets:pred[b].add(a)
  return {x:i for i,x in enumerate(TopologicalSorter({x:sorted(pred[x]) for x in sorted(pred)}).static_order())}
 order()
 files=sorted((OUT/"data/minecraft/worldgen/biome").glob("*.json"))
 for bp in files:add_sequence(load(bp)["features"][step],True)
 rank=order()
 for bp in files:
  d=load(bp);previous=d["features"][step]
  d["features"][step]=sorted(previous,key=rank.__getitem__)
  assert sorted(previous)==sorted(d["features"][step])
  save(bp.relative_to(OUT),d)

# Restore cross-mod/vanilla tag memberships for the five resurrected plants.
for source in sorted((REF/"ru-0561/data").glob("*/tags/**/*.json")):
 d=load(source)
 values=[]
 for entry in d.get("values",[]):
  name=entry if isinstance(entry,str) else entry["id"]
  if name.startswith("regions_unexplored:") and name.split(":",1)[1] in ownblocks:
   values.append(block(name))
 if values:
  save("data/"+source.relative_to(REF/"ru-0561/data").as_posix(),{"replace":False,"values":values})
save("data/neoforge/data_maps/item/compostables.json",{"values":{"ru_expansion:"+name:{"chance":0.3} for name in sorted(ownblocks)}})

# Copy the old block visual dependency graph to a private namespace.
oldassets=REF/"ru-0561/assets/regions_unexplored"
seenmodels=set();seentextures=set()
def legacy_asset(path):
 kind,rest=path.split("/",1)
 return kind+"/legacy/"+rest
def texture(id):
 if not id.startswith("regions_unexplored:"):return id
 path=id.split(":",1)[1];src=oldassets/"textures"/(path+".png")
 assert src.exists(),src
 dest=OUT/"assets/ru_expansion/textures"/(legacy_asset(path)+".png")
 dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
 if src.with_suffix(".png.mcmeta").exists():shutil.copy2(src.with_suffix(".png.mcmeta"),dest.with_suffix(".png.mcmeta"))
 seentextures.add(path)
 return "ru_expansion:"+legacy_asset(path)
def model(id):
 if not id.startswith("regions_unexplored:"):return id
 path=id.split(":",1)[1]
 result="ru_expansion:"+legacy_asset(path)
 if path in seenmodels:return result
 seenmodels.add(path)
 d=load(oldassets/"models"/(path+".json"))
 if "parent" in d:d["parent"]=model(d["parent"])
 if "textures" in d:d["textures"]={k:texture(v) for k,v in d["textures"].items()}
 save("assets/ru_expansion/models/"+legacy_asset(path)+".json",d)
 return result
def statewalk(d):
 if isinstance(d,dict):return {k:model(v) if k=="model" else statewalk(v) for k,v in d.items()}
 if isinstance(d,list):return [statewalk(x) for x in d]
 return d
for name in sorted(ownblocks):
 save("assets/ru_expansion/blockstates/"+name+".json",statewalk(load(oldassets/"blockstates"/(name+".json"))))
 m=model("regions_unexplored:item/"+name)
 save("assets/ru_expansion/items/"+name+".json",{"model":{"type":"minecraft:model","model":m,"tints":[{"type":"minecraft:grass","temperature":0.5,"downfall":1.0}] if name in {"medium_grass","stone_bud"} else [{"type":"minecraft:constant","value":-1}]}})
 loot=load(REF/"ru-0561/data/regions_unexplored/loot_table/blocks"/(name+".json"))
 save("data/ru_expansion/loot_table/blocks/"+name+".json",walk(loot,"loot"))
for lang in ["en_us","ru_ru"]:
 source=oldassets/"lang"/(lang+".json")
 translations=load(source) if source.exists() else {}
 save("assets/ru_expansion/lang/"+lang+".json",{"block.ru_expansion."+name:translations.get("block.regions_unexplored."+name,name.replace("_"," ").title()) for name in sorted(ownblocks)})
(ROOT/"port-input/generation-report.json").write_text(json.dumps(report,indent=2)+"\n")
print("Generated",len(affected),"biomes;",len(resources),"feature resources;",len(seenmodels),"models;",len(seentextures),"textures")
