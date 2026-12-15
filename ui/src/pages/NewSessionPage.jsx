import { useEffect, useState, useMemo } from 'react'
import { useSearchParams } from 'react-router-dom'
import Box from '@mui/material/Box'
import Typography from '@mui/material/Typography'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import TextField from '@mui/material/TextField'
import MenuItem from '@mui/material/MenuItem'
import Button from '@mui/material/Button'
import Alert from '@mui/material/Alert'
import Divider from '@mui/material/Divider'
import * as api from '../api.js'

export default function NewSessionPage() {
  const [searchParams] = useSearchParams()
  const preselectedZoneId = searchParams.get('zoneId')

  const [zones, setZones] = useState([])
  const [vehicles, setVehicles] = useState([])
  const [selectedZoneId, setSelectedZoneId] = useState(preselectedZoneId || '')
  const [selectedVehicleId, setSelectedVehicleId] = useState('')
  const [durationMinutes, setDurationMinutes] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([api.getZones(), api.getVehicles()])
      .then(([zonesData, vehiclesData]) => {
        setZones(zonesData || [])
        setVehicles(vehiclesData || [])
        if (preselectedZoneId) {
          setSelectedZoneId(preselectedZoneId)
        }
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [preselectedZoneId])

  const selectedZone = useMemo(
    () => zones.find((z) => String(z.id) === String(selectedZoneId)),
    [zones, selectedZoneId]
  )

  const durationOptions = useMemo(() => {
    if (!selectedZone) return []
    const min = selectedZone.minDurationMinutes || 30
    const max = selectedZone.maxDurationMinutes || 480
    const options = []
    for (let m = min; m <= max; m += 30) {
      const h = Math.floor(m / 60)
      const mins = m % 60
      let label
      if (h === 0) label = `${mins} minutes`
      else if (mins === 0) label = `${h} hour${h > 1 ? 's' : ''}`
      else label = `${h}h ${mins}min`
      options.push({ value: m, label })
    }
    return options
  }, [selectedZone])

  const calculatedPrice = useMemo(() => {
    if (!selectedZone || !durationMinutes) return null
    return (durationMinutes / 60) * selectedZone.pricePerHour
  }, [selectedZone, durationMinutes])

  const formatPrice = (price) => {
    if (price == null) return '-'
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'RSD',
      minimumFractionDigits: 2,
    }).format(price)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (!selectedZoneId || !selectedVehicleId || !durationMinutes) {
      setError('Please fill in all fields.')
      return
    }

    setSubmitting(true)
    try {
      const result = await api.createSession({
        zoneId: Number(selectedZoneId),
        vehicleId: Number(selectedVehicleId),
        durationMinutes: Number(durationMinutes),
      })
      if (result.paymentUrl) {
        window.location.href = result.paymentUrl
      } else {
        setError('No payment URL returned. Please try again.')
      }
    } catch (err) {
      setError(err.message || 'Failed to create session')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <Typography color="text.secondary">Loading...</Typography>
  }

  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
      <Card sx={{ maxWidth: 520, width: '100%' }}>
        <CardContent sx={{ p: 4 }}>
          <Typography variant="h5" sx={{ mb: 3, fontWeight: 700, color: 'primary.dark' }}>
            Start Parking Session
          </Typography>

          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}

          {vehicles.length === 0 && (
            <Alert severity="warning" sx={{ mb: 2 }}>
              You have no vehicles registered. Please add a vehicle first.
            </Alert>
          )}

          <Box component="form" onSubmit={handleSubmit}>
            <TextField
              select
              label="Parking Zone"
              fullWidth
              required
              value={selectedZoneId}
              onChange={(e) => {
                setSelectedZoneId(e.target.value)
                setDurationMinutes('')
              }}
              sx={{ mb: 2 }}
            >
              {zones.map((zone) => (
                <MenuItem key={zone.id} value={String(zone.id)}>
                  {zone.name} ({zone.code}) - {formatPrice(zone.pricePerHour)}/hr
                </MenuItem>
              ))}
            </TextField>

            <TextField
              select
              label="Vehicle"
              fullWidth
              required
              value={selectedVehicleId}
              onChange={(e) => setSelectedVehicleId(e.target.value)}
              disabled={vehicles.length === 0}
              sx={{ mb: 2 }}
            >
              {vehicles.map((v) => (
                <MenuItem key={v.id} value={String(v.id)}>
                  {v.licensePlate}
                </MenuItem>
              ))}
            </TextField>

            <TextField
              select
              label="Duration"
              fullWidth
              required
              value={durationMinutes}
              onChange={(e) => setDurationMinutes(e.target.value)}
              disabled={!selectedZoneId}
              sx={{ mb: 3 }}
            >
              {durationOptions.map((opt) => (
                <MenuItem key={opt.value} value={opt.value}>
                  {opt.label}
                </MenuItem>
              ))}
            </TextField>

            {calculatedPrice != null && (
              <>
                <Divider sx={{ mb: 2 }} />
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                  <Typography variant="body1" sx={{ fontWeight: 500 }}>
                    Total Price:
                  </Typography>
                  <Typography variant="h5" sx={{ fontWeight: 700, color: 'primary.main' }}>
                    {formatPrice(calculatedPrice)}
                  </Typography>
                </Box>
              </>
            )}

            <Button
              type="submit"
              variant="contained"
              fullWidth
              size="large"
              disabled={submitting || vehicles.length === 0}
            >
              {submitting ? 'Processing...' : 'Pay & Start Parking'}
            </Button>
          </Box>
        </CardContent>
      </Card>
    </Box>
  )
}
