import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Box from '@mui/material/Box'
import Typography from '@mui/material/Typography'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import Button from '@mui/material/Button'
import Grid from '@mui/material/Grid'
import Alert from '@mui/material/Alert'
import * as api from '../api.js'

export default function ZonesPage() {
  const [zones, setZones] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    api
      .getZones()
      .then((data) => setZones(data || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  const formatPrice = (price) => {
    if (price == null) return '-'
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'RSD',
      minimumFractionDigits: 2,
    }).format(price)
  }

  return (
    <Box>
      <Typography variant="h4" sx={{ mb: 3, fontWeight: 700, color: 'primary.dark' }}>
        Parking Zones
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {loading ? (
        <Typography color="text.secondary">Loading zones...</Typography>
      ) : zones.length === 0 ? (
        <Card>
          <CardContent>
            <Typography color="text.secondary">No parking zones available.</Typography>
          </CardContent>
        </Card>
      ) : (
        <Grid container spacing={3}>
          {zones.map((zone) => (
            <Grid size={{ xs: 12, sm: 6, md: 4 }} key={zone.id}>
              <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                <CardContent sx={{ flexGrow: 1 }}>
                  <Typography variant="h6" sx={{ fontWeight: 600, color: 'primary.dark', mb: 0.5 }}>
                    {zone.name}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                    Code: {zone.code}
                  </Typography>
                  <Typography variant="h5" sx={{ fontWeight: 700, color: 'primary.main', mb: 1 }}>
                    {formatPrice(zone.pricePerHour)}
                    <Typography component="span" variant="body2" color="text.secondary">
                      {' '}
                      / hour
                    </Typography>
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Duration: {zone.minDurationMinutes || 30} - {zone.maxDurationMinutes || 480} min
                  </Typography>
                </CardContent>
                <Box sx={{ p: 2, pt: 0 }}>
                  <Button
                    variant="contained"
                    fullWidth
                    onClick={() => navigate(`/sessions/new?zoneId=${zone.id}`)}
                  >
                    Park Here
                  </Button>
                </Box>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  )
}
