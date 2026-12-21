# Design decisions

Decisions made while testing on a physical Kompakt (November 2026), with the alternatives that were rejected.
Keep them unless the owner decides otherwise. Behavior details are in [ARCHITECTURE.md](ARCHITECTURE.md).

## Dice screen
- The latest result replaces the tapped icon for five seconds. Showing it below the icon was tried and replaced.
- Combine rolls is a button in a fixed bottom bar, not a switch. The bar shows total, count, Done and Reroll.
  There is no Clear: Done (or Back) ends the set and Combine rolls starts a new one.
- No roll history on the dice screen. A strip of recent rolls was tried and rejected as not minimal; a history,
  if ever added, belongs on a separate screen.
- Custom: the icon opens a full-page editor (as Mudita Soundscape and Pure Cycle), the label rolls. No modal.
- Coin shows Heads or Tails only; its 1/2 value is visible in the total.

## Settings and About
- One flat list without section headings and without row icons (same rows and sizes as Lifepoints). Row icons,
  if added later, should come from the starter for all apps at once.
- About keeps the app icon (AppConfig.ABOUT_HEADER = AboutHeader.Icon, the template's choice) and fits without
  scrolling. Only the e-mail is copyable (not the name): one tap copies exactly the address and the address reads
  "Email copied" for three seconds in place, without a status line.
- Privacy, Terms of use and Open source licenses are rows on About, each opening its own screen with a back arrow,
  as in the Kompakt app template (December 2026). A licence text opens as a document with the MMD scroll bar;
  Back returns to the same place in the list. Folded sections in one long About were replaced.

## Mudita Mindful Design (MMD 1.0.2)
- Top bar divider: MMD specifies 3 dp (TopAppBarDefaultsMMD.dividerLineHeight, zeroheight spec) but passes it to
  width(), so it draws 1 px. The app hides it and draws HorizontalDividerMMD (3 dp), as native Mudita apps show.
  Remove the workaround when MMD fixes TopAppBarMMD.
- Bottom bar line: 2 dp, NavigationBarDefaultsMMD.topDividerHeight (as Mudita Focus Timer and Steps).
- Switches stay SwitchMMD (52 × 32 dp). Smaller switches in Meditation and MuditaOS Settings are not MMD components.

## Icons (VIS-01)
- Dice and Coin use stroke 4.0 in a 100-unit viewBox: about 3.25 px on the Kompakt (480 × 800, 213 dpi), the same
  as native launcher icons. Measure on device screenshots across straight edges, not by stroke-width alone.
- Settings gear: six rounded teeth, outline stroke 1.8 dp, about 33 px like the Mudita InkApps gear.

## Translations
- In ka, lo, ml, my, si and ta some texts were shortened so the editor title, dice count and the Custom icon label
  stay on one line. Check these three places at 480 × 800 when changing any translation.

## Dedicated dice views (TASK-7, December 2026)
Spec: `ink-diceroller` backlog doc-1. Decided with a clickable mockup run on a physical Kompakt (the mockup is removed).
- The title on the dice screens is the view selector (title + chevron, "Select view" menu: All dice as a wide bar, the
  eight kinds as icon tiles in three columns, the active one inverted black with a thicker frame; chosen from five looks
  compared on the Kompakt, December 2026). The menu covers only the work area; a tap beside the tiles closes it.
  No icon next to Settings, no Back button as the way to switch views.
- All dice stays as in 1.0.0. The only new control is the chevron (AC36). Hold on a die opens its view without rolling.
- Tap rolls, hold is 500 ms (`HOLD_MILLIS`, to retune by feel on the device). A hold always swallows the tap, also where
  it has no action: two coins must not roll when the user holds them (the total is not available for coins).
- Dice per view: `MAX_DICE`, derived from space and legibility (see the layout comparison in iteration 2), not chosen
  upfront. The layout picks 1 to 4 columns for the biggest square cell (another column must win by more than 10 %), one
  size for all dice, short last row centred, no grid lines, no scrolling. States Single / Configuring / Playing, no Done.
- Total: at least two dice, all rolled. Layout chosen from two on the Kompakt: a quiet "Total" label in the corner, the
  result as the dominant element, the parts wrapped under a dotted line; the result shrinks only with many digits. It
  replaces only the work area. The bottom bar shows one button, "Tap to return"
  (no way to edit the dice count from Total); a tap on the panel or the button returns without rolling or changing
  results; nothing closes it by time. Coins take part like dice: heads is 1, tails is 2 (as Combine rolls already
  sums them), so the Total is always numeric; with Heads/Tails shown on the coins the panel adds "Heads = 1 · Tails = 2".
  Hold works in the Coin view like anywhere else: no gesture exception for coins.
- Configuring is the preparation of a new roll, not an edit of the last one: More dice and Edit clear every result,
  +/- work on unrolled dice, a tap on the work area rolls and collapses the controls.
- Select view: while open, the contextual bottom bar (Combine rolls, More dice, ...) is replaced by Cancel, which closes
  the menu. Opening Settings closes the menu; coming back never restores it.
- Die rendering: before and after a roll a die is drawn from the same outline, fitted to its own bounds and centred in
  the same cell, so nothing moves or resizes; only the facet lines go away and the number or pips appear. Stroke is
  capped at 4 dp.
- How to use has two parts for this release: Gestures (hold to focus, hold to see total) and How it works. "How
  randomness works" was dropped (the real code is `Random.nextInt(1, sides + 1)`; the text can return with the detail
  pages). It is a MMD `LazyColumnMMD`, which draws the scroll indicator; two tips per scroll step so a swipe never
  skips content. Section labels follow the app's `SettingsSection` pattern (titleLarge, bold) without a line of their
  own; dotted lines only separate tips inside a group. Future idea, not in this release: each tip opens a detail page
  (illustration left, title and short text, chevron right) without turning the guide into a plain Settings-like list.
- Settings follow variant C: Vibration, Keep screen on, Dark theme, Coin as numbers, Language, How to use, About. Tip jar
  is the fourth row of About, whose header is compact (icon 64 dp) so the four rows fit; Back from Tip jar returns to
  About. The same layout is an opt-in in the app template (`AppConfig.TIP_JAR_IN_ABOUT`).
- Limit: 20 dice (`MAX_DICE`, 4 columns x 5 rows, 77 dp each), accepted by the owner.
- D4: the number sits at the incenter of the triangle (13 % of the cell below the middle of its bounds).
- Results: D6 shows pips; other dice show the number inside a plain outline. A number over the faceted icon was
  unreadable on the device (facet lines cut the digits), so the faceted icon is for the empty state only. Before the
  first roll a die is an empty icon (D6: empty face). Coin follows the existing Heads/Tails or 1/2 setting.
- Custom in its view: a small "Range 1–N" label above the dice opens the existing editor. Changing the range clears the
  results (editing never rolls).
- System Back: closes the selector, then Total, then leaves the view for All dice. Configuring behaves like Playing.
- Remembered across launches: last view and its dice count. Never remembered: results, Configuring, Total.
- How to use is a row in Settings, a short black-and-white list with a picture left and text right; no onboarding.
- Open: final art for dice, pips, coin and the guide, and a capped stroke for the large single die (strokes scale with
  the icon and look heavy at one die). These come last.

## Ink Shared

Ink UI 0.2.0 supplies DottedDivider so fixes to the dotted pattern and theme colours can be shared.
Screens still choose placement and insets. The solid MMD top bar workaround stays separate.
No screen calls AppButton, so the button helpers and dice controls stay local.
Ink Tools 0.4.0 shares the screenshot engine while DiceRoller owns scenes, scripted rolls and interaction.
