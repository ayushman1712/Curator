# Design System Specification: The Cognitive Architect

This design system moves beyond the utility of a standard to-do list, reimagining task management as a high-end editorial experience. By leveraging Material Design 3 (MD3) logic through a lens of premium minimalism, we replace the "clutter" of traditional productivity apps with "intentional space."

## 1. Overview & Creative North Star
**Creative North Star: "The Digital Curator"**
The objective is to make the user feel like an editor of their own life, not a slave to a list. We achieve this by breaking the rigid, boxed-in grid of traditional Android apps. This system utilizes **intentional asymmetry**, **tonal layering**, and **breathing room** to guide the eye. Instead of a flat list, we treat the UI as a series of curated "exhibits" where tasks are elevated through sophisticated depth rather than heavy outlines.

---

## 2. Colors & Surface Philosophy
The palette uses a foundation of Deep Blue (`primary`) for authority, Soft Grey (`secondary`) for neutrality, and Vibrant Teal (`tertiary`) for moments of peak focus or completion.

### The "No-Line" Rule
**Strict Mandate:** Designers are prohibited from using 1px solid borders to section content. Boundaries must be defined solely through background color shifts or tonal transitions.
- **Example:** A task card (`surface-container-lowest`) should sit on a (`surface-container-low`) background. The edge is defined by the contrast in lightness, not a line.

### Surface Hierarchy & Nesting
Treat the UI as a physical stack of fine paper. 
- **Base Level:** `surface` (#f8f9fa)
- **Secondary Sections:** `surface-container-low` (#f3f4f5)
- **Active Cards:** `surface-container-lowest` (#ffffff)
- **High Importance/Modals:** `surface-container-highest` (#e1e3e4)

### The "Glass & Gradient" Rule
To escape the "flat" look, use **Glassmorphism** for floating elements like the Bottom Bar or FAB. 
- **Application:** Use `surface` colors at 85% opacity with a `16px` backdrop-blur. 
- **Signature Textures:** Apply a subtle linear gradient (Top-Left to Bottom-Right) from `primary` (#003f98) to `primary_container` (#1a56be) for Hero CTAs to provide "soul" and depth.

---

## 3. Typography: The Editorial Voice
We use a dual-typeface system to create an authoritative yet approachable hierarchy.

| Level | Token | Font | Size | Intent |
| :--- | :--- | :--- | :--- | :--- |
| **Display** | `display-lg` | Manrope | 3.5rem | High-impact "Daily Focus" numbers. |
| **Headline**| `headline-md`| Manrope | 1.75rem | Categorical headers (e.g., "Work"). |
| **Title**   | `title-md`    | Inter   | 1.125rem| Task titles. Bold and legible. |
| **Body**    | `body-md`     | Inter   | 0.875rem| Metadata (dates, notes). |
| **Label**   | `label-md`    | Inter   | 0.75rem | Micro-tags and status indicators. |

**The Hierarchy Strategy:** Manrope’s geometric nature provides a premium, architectural feel for large headers, while Inter’s high x-height ensures maximum readability for task descriptions at small scales.

---

## 4. Elevation & Depth: Tonal Layering
Traditional shadows are too "heavy" for this system. We convey depth through light and layering.

*   **The Layering Principle:** Place a `surface-container-lowest` card on top of a `surface-container-low` background to create a "Natural Lift."
*   **Ambient Shadows:** For floating action buttons (FABs), use a shadow with a `24px` blur at `6%` opacity. The shadow color must be a tinted version of `on-surface` (#191c1d) to mimic natural light.
*   **The "Ghost Border" Fallback:** If a container requires definition against an identical background, use the `outline-variant` (#c3c6d5) at **15% opacity**. Never use 100% opacity for borders.

---

## 5. Components & UI Elements

### Tasks & Cards
*   **Forbid Dividers:** Do not use horizontal lines between tasks. Use a `12` (3rem) spacing scale or a slight shift from `surface` to `surface-container-low`.
*   **Interaction:** On-press, the card should transition from `surface-container-lowest` to `primary-fixed` (#d9e2ff) to signify selection.

### Buttons (The Action Set)
*   **Primary:** Solid `primary` (#003f98) with `on-primary` (#ffffff) text. Use `full` (9999px) roundedness for a pill-shaped, modern look.
*   **Secondary:** `secondary-container` (#d9e0eb) background. No border.
*   **Tertiary (Accent):** Use `tertiary` (#004d4d) for "Complete" actions to provide a distinct, satisfying visual "pop" against the blue/grey theme.

### Selection & Input
*   **Checkboxes:** When checked, use `tertiary` (#004d4d) with a smooth scale-in animation.
*   **Input Fields:** Use a `surface-container-high` (#e7e8e9) fill. The active state is indicated by a 2px `primary` bottom-bar, rather than a full box stroke.

### Specialized Component: The Focus Sheet
A relevant addition for a to-do app: A "Focus Sheet" using **Glassmorphism**. A semi-transparent overlay that blurs the background tasks, forcing the user to focus on a single, high-priority item centered in `headline-lg`.

---

## 6. Do’s and Don’ts

### Do:
*   **Use Asymmetry:** Place a large `display-sm` date header on the left with significant whitespace on the right to create an editorial feel.
*   **Embrace Whitespace:** Use the `16` (4rem) spacing token between major task categories.
*   **Soft Transitions:** Animate color shifts between `surface` tiers to make the app feel alive.

### Don’t:
*   **Don't use pure black:** Use `on-surface` (#191c1d) for text to maintain a premium, softened contrast.
*   **Don't use 1px dividers:** It breaks the "curated" flow and makes the app look like a spreadsheet.
*   **Don't clutter the FAB:** Keep the Floating Action Button simple. A single `+` icon in `on-primary` is sufficient. No text labels on the FAB.

---

## 7. Roundedness & Geometry
Adhere to the MD3 scale but lean into the `xl` (1.5rem) for main containers to soften the "tech" feel and make it feel more "organic."
- **Small Components (Chips/Labels):** `sm` (0.25rem)
- **Cards/Input Fields:** `lg` (1rem)
- **Main Bottom Sheet/Modals:** `xl` (1.5rem)