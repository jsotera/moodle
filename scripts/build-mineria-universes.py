"""Genera el catálogo estable de mapas; no determina el azar de las extracciones."""

import argparse
from collections import Counter, deque
from pathlib import Path
import random

ROOT = Path(__file__).resolve().parents[1]
DEFAULT = ROOT / "projects/prom/ut04/MineriaEspacial/src/main/resources/universos"
ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
PREFIXES = {"mini": "dimi", "pequeno": "peque", "mediano": "medio",
            "grande": "grande", "profundo": "gigante"}


def build_world(identifier, category, count, ratio):
    rng = random.Random(identifier)
    depth_target = max(1, int(count * ratio))
    if category == "grande":
        depth_target = max(110, depth_target)
    depth_target = min(count, depth_target)
    graph = [set() for _ in range(count + 1)]
    depths = [0] * (count + 1)
    for node in range(1, depth_target + 1):
        graph[node - 1].add(node)
        graph[node].add(node - 1)
        depths[node] = node
    for node in range(depth_target + 1, count + 1):
        candidates = [p for p in range(node) if len(graph[p]) < 3 and depths[p] < depth_target]
        parent = rng.choice(candidates)
        graph[parent].add(node)
        graph[node].add(parent)
        depths[node] = depths[parent] + 1
    buckets = {}
    for node, depth in enumerate(depths):
        buckets.setdefault(depth, []).append(node)
    # Los ciclos locales no acortan la profundidad prevista del recorrido.
    for _ in range(count * 3):
        a = rng.randrange(count + 1)
        if len(graph[a]) == 4:
            continue
        candidates = [b for d in range(max(0, depths[a] - 1), depths[a] + 2)
                      for b in buckets.get(d, [])
                      if b != a and b not in graph[a] and len(graph[b]) < 4]
        if candidates:
            b = rng.choice(candidates)
            graph[a].add(b)
            graph[b].add(a)
    labels = ["BASE"]
    used = {"BASE"}
    while len(labels) <= count:
        label = "A-" + "".join(rng.choices(ALPHABET, k=5))
        if label not in used:
            used.add(label)
            labels.append(label)
    records = []
    for node in range(count + 1):
        if node == 0:
            mineral = minimum = maximum = fuel = 0
        else:
            fuel = 20 if node <= depth_target and depths[node] % 2 == 0 else (
                rng.randint(5, 20) if rng.random() < 0.25 else 0)
            if fuel > 0 and rng.random() < 0.25 and node != 1:
                mineral = minimum = maximum = 0
            else:
                minimum = rng.randint(1, 4)
                maximum = rng.randint(minimum + 2, minimum + 6)
                mineral = rng.randint(maximum + 1, 2 * maximum - 1)
        ports = ["-"] * 4
        neighbours = sorted(graph[node])
        rng.shuffle(neighbours)
        for port, neighbour in zip(rng.sample(range(4), len(neighbours)), neighbours):
            ports[port] = labels[neighbour]
        records.append([labels[node], mineral, minimum, maximum, fuel, *ports])
    distances = {0: 0}
    pending = deque([0])
    while pending:
        a = pending.popleft()
        assert len(graph[a]) <= 4
        for b in graph[a]:
            assert a in graph[b]
            if b not in distances:
                distances[b] = distances[a] + 1
                pending.append(b)
    assert len(distances) == count + 1
    depth = max(distances.values())
    assert depth == depth_target
    assert len({r[0] for r in records}) == count + 1
    assert all(0 <= row[4] <= 20 for row in records)
    name = "Galaxia " + "".join(rng.choices(ALPHABET, k=4))
    return name, depth, records


def generate(destination):
    destination.mkdir(parents=True, exist_ok=True)
    configs = [
        ("mini", 2, 4, .65, {1: 3, 2026: 4}),
        ("pequeno", 6, 12, .75, {17: 8}),
        ("mediano", 25, 60, .65, {42: 36}),
        ("grande", 150, 300, .65, {9876: 220}),
        ("profundo", 500, 800, .70, {90001: 650}),
    ]
    id_rng = random.Random(73429)
    used = {identifier for *_, fixed in configs for identifier in fixed}
    index = []
    label_rng = random.Random(582047)
    used_labels = set()
    for category, low, high, ratio, fixed in configs:
        identifiers = list(fixed)
        while len(identifiers) < 20:
            identifier = id_rng.randint(10000, 999999)
            if identifier not in used:
                used.add(identifier)
                identifiers.append(identifier)
        for identifier in identifiers:
            count = fixed.get(identifier, random.Random(identifier + 39).randint(low, high))
            name, depth, records = build_world(identifier, category, count, ratio)
            public_id = f"{PREFIXES[category]}-{label_rng.randint(1000, 9999)}"
            while public_id in used_labels:
                public_id = f"{PREFIXES[category]}-{label_rng.randint(1000, 9999)}"
            used_labels.add(public_id)
            filename = f"U-{public_id}.csv"
            content = f"# universo;{public_id};{name};{category};{depth}\n"
            content += "ID;MINERAL;MIN;MAX;COMBUSTIBLE;CONEXION1;CONEXION2;CONEXION3;CONEXION4\n"
            content += "\n".join(";".join(map(str, row)) for row in records) + "\n"
            (destination / filename).write_text(content, encoding="utf-8", newline="\n")
            index.append((public_id, name, category, count, depth, filename))
    index.sort(key=lambda row: (next(i for i, c in enumerate(configs) if c[0] == row[2]), row[0]))
    (destination / "indice.csv").write_text(
        "ID;NOMBRE;CATEGORIA;ASTEROIDES;PROFUNDIDAD;ARCHIVO\n"
        + "\n".join(";".join(map(str, row)) for row in index) + "\n",
        encoding="utf-8", newline="\n")
    print(f"{destination}: {len(index)} universos; {dict(Counter(row[2] for row in index))}.")
    return index


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dest", type=Path, default=DEFAULT)
    args = parser.parse_args()
    generate(args.dest)
