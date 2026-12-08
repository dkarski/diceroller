"""Store screenshots of DiceRoller (see store_shots.py).

Dice results are scripted: prepare() writes the rolls the screen needs to files/store_rolls of the .test app, and the
debug build (app/src/debug/.../DefaultDiceRandom.kt, absent from release) returns them in order. Values are those of
the screenshots published with 1.0.0.
"""
import tempfile
from pathlib import Path

TIME = '2026-11-30 10:00'
APP = 'dev.dkarski.diceroller.test'


def rolls(*values):
    def prepare(ui):
        ui.adb('shell', f"run-as {APP} sh -c 'mkdir -p files; echo {",".join(map(str, values))} > files/store_rolls'")
    return prepare


def dark(ui):
    """Dark theme in the settings of the .test app (data/SettingsStore.kt), then the rolls for this screen."""
    with tempfile.TemporaryDirectory() as tmp:
        path = Path(tmp) / 'settings.xml'
        path.write_text("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n"
                        '    <string name="language">en</string>\n    <boolean name="dark_theme" value="true" />\n</map>\n')
        ui._put(path, 'shared_prefs/settings.xml')
    rolls(7)(ui)


def combine(ui):
    ui.tap('Combine rolls')
    for die in ('D6', 'D4', 'D8'):
        ui.tap(f'Roll {die}')


SHOTS = [
    dict(name='01-roll', reset=dict(language='en'), prepare=rolls(17), steps=[lambda ui: ui.tap('Roll D20')]),
    dict(name='02-combine', reset=dict(language='en'), prepare=rolls(4, 4, 6), steps=[combine]),
    dict(name='03-custom', reset=dict(language='en'), steps=[lambda ui: ui.tap('Change custom range*')]),
    dict(name='04-settings', reset=dict(language='en'), steps=[lambda ui: ui.tap('Settings')]),
    dict(name='05-dark', reset=dict(language='en'), prepare=dark, steps=[lambda ui: ui.tap('Roll D12')]),
]
