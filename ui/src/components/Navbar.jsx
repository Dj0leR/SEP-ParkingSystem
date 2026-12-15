import { useNavigate, Link as RouterLink } from 'react-router-dom'
import AppBar from '@mui/material/AppBar'
import Toolbar from '@mui/material/Toolbar'
import Typography from '@mui/material/Typography'
import Button from '@mui/material/Button'
import Box from '@mui/material/Box'
import { useAuth } from '../auth.jsx'

export default function Navbar() {
  const { isAuthenticated, user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <AppBar position="sticky" sx={{ bgcolor: 'primary.dark' }}>
      <Toolbar>
        <Typography
          variant="h6"
          component={RouterLink}
          to="/"
          sx={{
            color: '#fff',
            textDecoration: 'none',
            fontWeight: 500,
            mr: 4,
            '&:hover': { textDecoration: 'none' },
          }}
        >
          Online Parking
        </Typography>

        {isAuthenticated && (
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button color="inherit" component={RouterLink} to="/zones">
              Zones
            </Button>
            <Button color="inherit" component={RouterLink} to="/vehicles">
              Vehicles
            </Button>
            <Button color="inherit" component={RouterLink} to="/sessions">
              Sessions
            </Button>
          </Box>
        )}

        <Box sx={{ flexGrow: 1 }} />

        {isAuthenticated ? (
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <Typography variant="body2" sx={{ color: 'secondary.light' }}>
              {user?.email}
            </Typography>
            <Button color="inherit" onClick={handleLogout} variant="outlined" size="small">
              Logout
            </Button>
          </Box>
        ) : (
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button color="inherit" component={RouterLink} to="/login">
              Login
            </Button>
            <Button color="inherit" component={RouterLink} to="/register" variant="outlined" size="small">
              Register
            </Button>
          </Box>
        )}
      </Toolbar>
    </AppBar>
  )
}
