"""Rebuild from pinned Mojang and Fabric artifacts with JDK 21 and Python 3.10+."""
import concurrent.futures, hashlib, io, json, os, pathlib, shutil, subprocess, zipfile

Path = pathlib.Path
root = Path(__file__).resolve().parent
os.chdir(root)
deps = json.loads(Path("dependencies.json").read_text())
Path("build").mkdir(exist_ok=True)
os.chdir("build")

def fetch(item):
    path, (url, digest) = item
    target = Path(path)
    target.parent.mkdir(exist_ok=True)
    if not target.exists():
        subprocess.run(["curl", "-fsSL", "--retry", "3", "-o", path, url], check=True)
    if hashlib.sha256(target.read_bytes()).hexdigest() != digest:
        target.unlink()
        raise ValueError("Checksum mismatch: " + path)

with concurrent.futures.ThreadPoolExecutor(6) as pool:
    list(pool.map(fetch, deps.items()))

def run(*args):
    subprocess.run(args, check=True)

def remap(src, dst, mappings, before, after, *classpath):
    Path(dst).unlink(missing_ok=True)
    run("java","-Xmx2G","-jar","tr.jar",src,dst,mappings,before,after,*classpath)

for name in ("inter","yarn"):
    with zipfile.ZipFile(name+".jar") as jar:
        Path(name).write_bytes(jar.read("mappings/mappings.tiny"))
if not Path("named.jar").exists() or not Path("i.jar").exists():
    remap("lib/client.jar","i.jar","inter","official","intermediary")
    remap("i.jar","named.jar","yarn","intermediary","named")

api = next(Path("loader").glob("fabric-api-*.jar"))
with zipfile.ZipFile(api) as bundle, zipfile.ZipFile("api.jar","w") as out:
    for name in bundle.namelist():
        if name.startswith(tuple("META-INF/jars/fabric-"+n for n in
                                 ["api-base-","key-binding-api-","lifecycle-events-","screen-api-"])):
            with zipfile.ZipFile(io.BytesIO(bundle.read(name))) as module:
                for file in module.namelist():
                    if file.startswith("net/") and file.endswith(".class"):
                        out.writestr(file,module.read(file))
remap("api.jar","api-n.jar","yarn","intermediary","named","i.jar")
cp = os.pathsep.join(["named.jar","api-n.jar","lib/*","loader/*"])
shutil.rmtree("classes",ignore_errors=True)
shutil.copytree("../resources","classes")
run("javac","-source","21","-target","21","-encoding","UTF-8","-proc:none","-cp",cp,"-d","classes",
    *sorted(Path("../src").rglob("*.java")))
run("javac","-cp","classes","-d","tests","../tests/Check.java")
run("java","-ea","-cp",os.pathsep.join(["classes","tests"]),"net.testmaster7.legacy.Check")
run("jar","cf","dev.jar","-C","classes",".")
name = "legacy-network-engine-1.0.0+1.21.11.jar"
remap("dev.jar",name,"yarn","named","intermediary","named.jar","api-n.jar")
print("Built",Path(name).resolve())
