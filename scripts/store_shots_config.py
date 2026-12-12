"""Store screenshots of DiceRoller (see store_shots.py).

Dice results are scripted: prepare() writes the rolls the screen needs to files/store_rolls of the .test app, and the
debug build (app/src/debug/.../DefaultDiceRandom.kt, absent from release) returns them in order. Values are those of
the screenshots published so far.
"""
TIME = '2026-11-30 10:00'
APP = 'dev.dkarski.diceroller.test'


def rolls(*values):
    def prepare(ui):
        ui.adb('shell', f"run-as {APP} sh -c 'mkdir -p files; echo {",".join(map(str, values))} > files/store_rolls'")
    return prepare


def combine(ui):
    ui.tap('Combine rolls')
    for die in ('D6', 'D4', 'D8'):
        ui.tap(f'Roll {die}')


SELECTOR = 'DiceRoller, Select view'


def d6_view(ui):
    ui.tap(SELECTOR)
    ui.tap('D6')


def total(ui):
    d6_view(ui)
    ui.tap('More dice')
    ui.tap('Add a die')
    ui.tap('Add a die')
    ui.tap('Roll D6')
    ui.hold('Roll D6')


SHOTS = [
    dict(name='01-roll', reset=dict(language='en'), prepare=rolls(17), steps=[lambda ui: ui.tap('Roll D20')]),
    dict(name='02-combine', reset=dict(language='en'), prepare=rolls(4, 4, 6), steps=[combine]),
    dict(name='03-dice-view', reset=dict(language='en'), prepare=rolls(3), steps=[d6_view, lambda ui: ui.tap('Roll D6')]),
    dict(name='04-total', reset=dict(language='en'), prepare=rolls(4, 3, 6, 6), steps=[total]),
    dict(name='05-select-view', reset=dict(language='en'), steps=[lambda ui: ui.tap(SELECTOR)]),
]
