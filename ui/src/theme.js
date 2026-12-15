import { createTheme } from '@mui/material/styles'

export const PALETTE = {
  ash: '#cad2c5',
  sage: '#84a98c',
  green: '#52796f',
  slate: '#354f52',
  charcoal: '#2f3e46',
}

export const theme = createTheme({
  palette: {
    primary: { main: PALETTE.green, dark: PALETTE.slate, light: PALETTE.sage, contrastText: '#fff' },
    secondary: { main: PALETTE.sage, dark: PALETTE.green, light: PALETTE.ash, contrastText: PALETTE.charcoal },
    text: { primary: PALETTE.charcoal, secondary: 'rgba(47, 62, 70, 0.7)' },
    divider: PALETTE.ash,
    background: { default: '#f4f6f3', paper: '#fff' },
  },
  shape: { borderRadius: 6 },
  typography: {
    fontFamily: 'Roboto, "Helvetica Neue", sans-serif',
    button: { fontWeight: 500, letterSpacing: '0.03em' },
  },
  components: {
    MuiTextField: {
      defaultProps: { size: 'small' },
    },
    MuiButton: {
      defaultProps: { disableElevation: true },
    },
    MuiTableContainer: {
      styleOverrides: { root: { marginBottom: 8 } },
    },
    MuiTableCell: {
      styleOverrides: {
        root: { fontVariantNumeric: 'tabular-nums', textAlign: 'right' },
        head: { fontWeight: 500, color: PALETTE.slate, borderBottom: `2px solid ${PALETTE.slate}`, textAlign: 'right' },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          '.MuiTableBody-root &:nth-of-type(odd)': { backgroundColor: 'rgba(202, 210, 197, 0.25)' },
          '&:last-child td': { borderBottom: 0 },
        },
      },
    },
  },
})
