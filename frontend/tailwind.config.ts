import type { Config } from 'tailwindcss'

export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        mundir: {
          DEFAULT: '#4D4634',
          dark: '#1e1c12',
          light: '#5c5440',
        },
        gold: {
          DEFAULT: '#F39200',
          hover: '#d97f00',
        },
        steel: '#707276',
        sky: '#293757',
        wave: '#035C6B',
        surface: '#2a2718',
        border: '#3d3a2a',
        text: {
          primary: '#F5F0E8',
          muted: '#A89F8C',
        },
        crit: {
          critical: '#E53935',
          high: '#FF6F00',
          medium: '#F39200',
          low: '#4CAF50',
        },
      },
      fontFamily: {
        sans: ['"UAF Sans"', '"Roboto Condensed"', 'sans-serif'],
      },
      borderRadius: {
        DEFAULT: '4px',
      },
    },
  },
  plugins: [],
} satisfies Config
