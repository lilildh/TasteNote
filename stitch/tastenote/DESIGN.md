---
name: TasteNote
colors:
  surface: '#fcf9f8'
  surface-dim: '#dcd9d9'
  surface-bright: '#fcf9f8'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f6f3f2'
  surface-container: '#f0eded'
  surface-container-high: '#eae7e7'
  surface-container-highest: '#e4e2e1'
  on-surface: '#1b1c1c'
  on-surface-variant: '#5b403e'
  inverse-surface: '#303030'
  inverse-on-surface: '#f3f0ef'
  outline: '#8f6f6d'
  outline-variant: '#e4bebb'
  surface-tint: '#ba1725'
  primary: '#b71423'
  on-primary: '#ffffff'
  primary-container: '#db3239'
  on-primary-container: '#fffbff'
  inverse-primary: '#ffb3ae'
  secondary: '#5d5f5f'
  on-secondary: '#ffffff'
  secondary-container: '#dcdddd'
  on-secondary-container: '#5f6161'
  tertiary: '#006857'
  on-tertiary: '#ffffff'
  tertiary-container: '#00846f'
  on-tertiary-container: '#f4fffa'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffdad7'
  primary-fixed-dim: '#ffb3ae'
  on-primary-fixed: '#410005'
  on-primary-fixed-variant: '#930016'
  secondary-fixed: '#e2e2e2'
  secondary-fixed-dim: '#c6c6c7'
  on-secondary-fixed: '#1a1c1c'
  on-secondary-fixed-variant: '#454747'
  tertiary-fixed: '#7ef7db'
  tertiary-fixed-dim: '#5fdbbf'
  on-tertiary-fixed: '#00201a'
  on-tertiary-fixed-variant: '#005143'
  background: '#fcf9f8'
  on-background: '#1b1c1c'
  surface-variant: '#e4e2e1'
typography:
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 28px
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  body-lg:
    fontFamily: Be Vietnam Pro
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Be Vietnam Pro
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-lg:
    fontFamily: Be Vietnam Pro
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
  label-sm:
    fontFamily: Be Vietnam Pro
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
  headline-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 28px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 4px
  gutter: 12px
  margin-mobile: 16px
  margin-desktop: 24px
  stack-sm: 8px
  stack-md: 16px
  stack-lg: 24px
---

## Brand & Style
The design system is engineered for a lightweight, community-driven culinary social platform. The brand personality is **Appetizing, Social, and Vibrant**, prioritizing visual content (food photography) while maintaining a high-quality editorial feel.

The aesthetic follows a **Modern/Corporate** style with a lifestyle-centric twist. It utilizes heavy whitespace to allow high-saturation food photography to serve as the primary visual driver. The interface remains unobtrusive, employing a "content-first" hierarchy where UI elements act as functional frames rather than decorative distractions.

## Colors
The palette is centered around a singular high-energy **Action Color** (Tomato Red) to stimulate appetite and signal interactivity. 

- **Primary (#FF4D4F):** Used for CTA buttons, active states, and key highlights. It should be used sparingly to maintain its impact.
- **Secondary/Surface (#F5F5F5):** Used for card backgrounds, section dividers, and input field fills.
- **Neutral/Text (#262626):** A deep charcoal for primary text to ensure high contrast against the white background without the harshness of pure black.
- **Background (#FFFFFF):** The canvas for the entire application, ensuring a clean and "breezy" browsing experience.

## Typography
The typography system uses **Plus Jakarta Sans** for headlines to provide a friendly, rounded geometric feel that aligns with the "foodie" lifestyle. **Be Vietnam Pro** is used for body text and labels for its contemporary proportions and exceptional readability at small sizes.

For Chinese text rendering, use system fallbacks (PingFang SC, Hiragino Sans GB, Microsoft YaHei) to maintain a clean, sans-serif look. Headlines should be bold and impactful to establish clear content hierarchy.

## Layout & Spacing
The layout uses a **Fluid Grid** model optimized for a "waterfall" or masonry-style discovery feed.

- **Mobile:** A 2-column masonry grid for the discovery feed with 12px gutters and 16px side margins.
- **Desktop:** A multi-column (up to 5) fixed-width grid (max-width 1200px) centered in the viewport.
- **Rhythm:** An 8px-based spacing system handles the vertical rhythm between cards and text blocks, while 4px units are used for internal element alignment (e.g., icon to text).

## Elevation & Depth
This design system utilizes **Tonal Layers** combined with **Ambient Shadows** to create a sense of approachability.

- **Level 0 (Base):** Pure white background.
- **Level 1 (Cards):** Subtle, highly-diffused shadow (Y: 4px, Blur: 12px, 5% Black) to lift content cards off the base without creating heavy visual noise.
- **Level 2 (Floating/Modals):** Stronger shadow (Y: 8px, Blur: 24px, 10% Black) used for bottom sheets and navigation bars to indicate they sit above the content.
- **Level 3 (Interactive):** When a card is pressed, it should subtly scale down (98%) rather than increasing shadow, emphasizing a tactile, physical feel.

## Shapes
The shape language is consistently **Rounded**, reflecting a soft and welcoming brand voice. 

- **Cards:** Use `rounded-lg` (16px) to create a friendly, modern container for food imagery.
- **Buttons:** Use `rounded-xl` (24px) or full pill-shape for primary actions to make them appear "squishy" and tappable.
- **Avatars:** Strictly circular (pill-shaped) to distinguish users from content cards.
- **Tags/Chips:** Small pill shapes to keep the UI feeling organized and easy to navigate.

## Components
- **Feed Cards:** The core component. 16px corner radius, image-dominant, with a 2-line title limit. The bottom section includes the user avatar, name, and a "like" heart icon.
- **Buttons:** 
  - *Primary:* Solid Tomato Red with white text. 
  - *Secondary:* Light Gray (#F5F5F5) with dark text. 
  - *Icon:* Ghost style with no border, using subtle gray icons that turn Tomato Red when active.
- **Chips:** Used for food categories (e.g., "Japanese," "Vegan"). Filled with #F5F5F5 and 12px horizontal padding.
- **Input Fields:** 12px rounded corners, #F5F5F5 background, no border in default state, primary color border on focus.
- **Tabs:** Simple text tabs with a 2px Tomato Red underline for the active state. No bounding box for a cleaner look.
- **Bottom Navigation:** Fixed white bar with 8px blur background. Icons have an active state in Tomato Red.