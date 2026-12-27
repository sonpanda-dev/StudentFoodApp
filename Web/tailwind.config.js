/** @type {import('tailwindcss').Config} */
const withOpacity = (varName) => `rgb(var(${varName}) / <alpha-value>)`;

export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      fontFamily: {
        sans: ['"Be Vietnam Pro"', 'system-ui', '-apple-system', 'Segoe UI', 'sans-serif'],
        logo: ['"SFoodLogo"', '"Be Vietnam Pro"', 'sans-serif'],
      },
      colors: {
        sf: {
          primary: withOpacity('--sf-primary-rgb'),
          'primary-light': withOpacity('--sf-primary-light-rgb'),
          'primary-dark': withOpacity('--sf-primary-dark-rgb'),
          'primary-container': withOpacity('--sf-primary-container-rgb'),
          'on-primary': withOpacity('--sf-on-primary-rgb'),
          'on-primary-container': withOpacity('--sf-on-primary-container-rgb'),
          soft: withOpacity('--sf-soft-container-rgb'),
          'card-border': withOpacity('--sf-card-border-rgb'),
          'secondary-container': withOpacity('--sf-secondary-container-rgb'),
          bg: withOpacity('--sf-bg-rgb'),
          surface: withOpacity('--sf-surface-rgb'),
          'surface-variant': withOpacity('--sf-surface-variant-rgb'),
          'on-surface': withOpacity('--sf-on-surface-rgb'),
          'on-surface-variant': withOpacity('--sf-on-surface-variant-rgb'),
          outline: withOpacity('--sf-outline-rgb'),
          'outline-variant': withOpacity('--sf-outline-variant-rgb'),
          'brand-title': withOpacity('--sf-brand-title-rgb'),
          'status-open': 'var(--sf-status-open)',
          'status-open-container': 'var(--sf-status-open-container)',
          'status-closing': 'var(--sf-status-closing)',
          'status-closing-container': 'var(--sf-status-closing-container)',
          'status-closed': 'var(--sf-status-closed)',
          'status-closed-container': 'var(--sf-status-closed-container)',
        },
      },
      zIndex: {
        dropdown: '20',
        sticky: '30',
        drawer: '40',
        modal: '50',
        toast: '60',
      },
    },
  },
  plugins: [],
};
