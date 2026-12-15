import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Box from '@mui/material/Box'
import Typography from '@mui/material/Typography'
import Button from '@mui/material/Button'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import Grid from '@mui/material/Grid'
import Chip from '@mui/material/Chip'
import Alert from '@mui/material/Alert'
import { useAuth } from '../auth.jsx'
import * as api from '../api.js'

export default function DashboardPage() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [activeSessions, setActiveSessions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api
      .getActiveSessions()
      .then((data) => setActiveSessions(data || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  return (
    <Box>
      <Typography variant="h4" sx={{ mb: 1, fontWeight: 700, color: 'primary.dark' }}>
        Welcome, {user?.firstName || 'User'}
      </Typography>
      <Typography variant="body1" sx={{ mb: 4, color: 'text.secondary' }}>
        Manage your parking sessions, vehicles, and browse available zones.
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid size={{ xs: 12, sm: 4 }}>
          <Card
            sx={{ cursor: 'pointer', '&:hover': { boxShadow: 4 } }}
            onClick={() => navigate('/sessions/new')}
          >
            <CardContent sx={{ textAlign: 'center', py: 4 }}>
              <Typography variant="h6" sx={{ fontWeight: 600, color: 'primary.main' }}>
                Start Parking
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                Begin a new parking session
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <Card
            sx={{ cursor: 'pointer', '&:hover': { boxShadow: 4 } }}
            onClick={() => navigate('/vehicles')}
          >
            <CardContent sx={{ textAlign: 'center', py: 4 }}>
              <Typography variant="h6" sx={{ fontWeight: 600, color: 'primary.main' }}>
                My Vehicles
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                Manage your registered vehicles
              </Typography>
            </CardContent>
          </Card>
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <Card
            sx={{ cursor: 'pointer', '&:hover': { boxShadow: 4 } }}
            onClick={() => navigate('/zones')}
          >
            <CardContent sx={{ textAlign: 'center', py: 4 }}>
              <Typography variant="h6" sx={{ fontWeight: 600, color: 'primary.main' }}>
                Browse Zones
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                View available parking zones
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <Typography variant="h5" sx={{ mb: 2, fontWeight: 600, color: 'primary.dark' }}>
        Active Sessions
        {!loading && (
          <Chip
            label={activeSessions.length}
            color="primary"
            size="small"
            sx={{ ml: 2, verticalAlign: 'middle' }}
          />
        )}
      </Typography>

      {loading ? (
        <Typography color="text.secondary">Loading...</Typography>
      ) : activeSessions.length === 0 ? (
        <Card>
          <CardContent>
            <Typography color="text.secondary">
              No active parking sessions. Start one from the Zones page.
            </Typography>
          </CardContent>
        </Card>
      ) : (
        <Grid container spacing={2}>
          {activeSessions.map((session) => (
            <Grid size={{ xs: 12, sm: 6 }} key={session.id}>
              <Card>
                <CardContent>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                    <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>
                      {session.zoneName || 'Zone'}
                    </Typography>
                    <Chip label="ACTIVE" color="success" size="small" />
                  </Box>
                  <Typography variant="body2" color="text.secondary">
                    Vehicle: {session.licensePlate}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Ends: {session.endTime ? new Date(session.endTime).toLocaleString() : '-'}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  )
}
