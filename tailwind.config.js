/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/main/resources/templates/**/*.{html,js}",  // for Thymeleaf templates
    "./src/main/resources/static/**/*.{html,js}"
  ],
  theme: {
    extend: {},
  },
  plugins: [],
  darkMode: 'class',
  safelist: [
    {
      pattern: /(bg|text|border)-(red|green|blue|yellow)-(50|300|400|800)/,
      variants: ['dark'],
    },
  ],
}

