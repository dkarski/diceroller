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
