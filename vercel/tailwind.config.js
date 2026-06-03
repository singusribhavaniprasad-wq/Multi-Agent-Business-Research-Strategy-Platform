/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        obsidianBg: '#09090B',
        obsidianSurface: '#121214',
        obsidianBorder: '#222226',
        accentIndigo: '#818CF8',
        accentCyan: '#22D3EE',
        activeGreen: '#10B981',
        warningOrange: '#FB923C',
        dangerRed: '#FB7185',
        textWhite: '#F8FAFC',
        textGrey: '#E2E8F0',
        textMuted: '#64748B',
      },
    },
  },
  plugins: [],
}
