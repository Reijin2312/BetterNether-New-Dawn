"""Run against a disposable Minecraft 26.x server with BetterNether installed.

Pass the Java launch command after the server directory, without the world or
server port arguments. The test starts its own world and uses an ephemeral port.
"""

import argparse
import subprocess
import tempfile
import time
import uuid
from pathlib import Path


def wait_for(log, process, expected, timeout):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        output = log.read_text(encoding='utf-8', errors='replace')
        if all(marker in output for marker in expected):
            return
        if process.poll() is not None:
            raise RuntimeError(f"Minecraft exited with code {process.returncode}")
        time.sleep(0.25)
    raise AssertionError(f"Missing server output: {', '.join(expected)}")


def check_boats(server, launch):
    world = 'lava-boats-' + uuid.uuid4().hex[:8]
    with tempfile.TemporaryDirectory() as temp:
        log = Path(temp) / 'server.log'
        with log.open('wb') as output, subprocess.Popen(
            [*launch, 'nogui', '--world', world, '--port', '0'], cwd=server,
            stdin=subprocess.PIPE, stdout=output, stderr=subprocess.STDOUT, text=True,
        ) as process:
            def send(*lines):
                process.stdin.write('\n'.join(lines) + '\n')
                process.stdin.flush()

            try:
                wait_for(log, process, (')! For help, type',), 240)
                send('forceload add 16 0 31 15')
                time.sleep(5)
                send(
                    'fill 18 199 2 27 199 11 minecraft:netherrack',
                    'fill 18 200 2 27 200 11 minecraft:netherrack',
                    'fill 19 200 3 26 200 10 minecraft:lava',
                    'summon minecraft:oak_boat 21.5 202 6.5 {cType:"crimson",Tags:["nether_lava_boat"]}',
                    'summon minecraft:oak_chest_boat 24.5 202 6.5 {cType:"warped",Tags:["nether_lava_chest_boat"]}',
                    'summon minecraft:oak_boat 23.5 202 9.5 {Tags:["ordinary_lava_control"]}',
                )
                wait_for(log, process, ('Summoned new Crimson Boat', 'Summoned new Warped Boat with Chest'), 25)
                time.sleep(2)
                boats = ((21, 'boat'), (24, 'chest_boat'))
                for x, boat in boats:
                    send(f'summon minecraft:pig {x}.5 203 6.5 {{Tags:["nether_rider_{boat}"]}}')
                time.sleep(0.5)
                for _, boat in boats:
                    send(f'ride @e[tag=nether_rider_{boat},limit=1] mount @e[tag=nether_lava_{boat},limit=1]')
                wait_for(log, process, ('Pig started riding Crimson Boat', 'Pig started riding Warped Boat with Chest'), 20)
                time.sleep(12)
                for _, boat in boats:
                    send(f'execute positioned 23 200 6 as @e[tag=nether_lava_{boat},distance=..6] on passengers if entity @s[tag=nether_rider_{boat}] run say CHECK_LAVA_{boat}')
                send('execute unless entity @e[tag=ordinary_lava_control] run say CHECK_LAVA_CONTROL')
                wait_for(log, process, ('CHECK_LAVA_boat', 'CHECK_LAVA_chest_boat', 'CHECK_LAVA_CONTROL'), 15)
            except Exception:
                print('\n'.join(log.read_text(encoding='utf-8', errors='replace').splitlines()[-40:]))
                raise
            finally:
                if process.poll() is None:
                    send('stop')
                    try:
                        process.wait(timeout=45)
                    except subprocess.TimeoutExpired:
                        process.kill()
                        process.wait()
            if process.returncode:
                raise RuntimeError(f"Minecraft exited with code {process.returncode}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('server', type=Path)
    parser.add_argument('launch', nargs=argparse.REMAINDER)
    args = parser.parse_args()
    if not args.launch or not (args.server / 'eula.txt').is_file():
        parser.error('pass a disposable Minecraft server directory and its Java launch command')
    check_boats(args.server, args.launch)
    print('Lava boat and chest boat passengers survived. The oak boat burned.')


if __name__ == '__main__':
    main()
