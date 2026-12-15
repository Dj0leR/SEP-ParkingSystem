import { useEffect, useState } from 'react'
import Box from '@mui/material/Box'
import Typography from '@mui/material/Typography'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import TextField from '@mui/material/TextField'
import Button from '@mui/material/Button'
import Alert from '@mui/material/Alert'
import List from '@mui/material/List'
import ListItem from '@mui/material/ListItem'
import ListItemText from '@mui/material/ListItemText'
import IconButton from '@mui/material/IconButton'
import Paper from '@mui/material/Paper'
import * as api from '../api.js'

export default function VehiclesPage() {
  const [vehicles, setVehicles] = useState([])
  const [licensePlate, setLicensePlate] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [addError, setAddError] = useState('')

  const fetchVehicles = () => {
    setLoading(true)
    api
      .getVehicles()
      .then((data) => setVehicles(data || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    fetchVehicles()
  }, [])

  const handleAdd = async (e) => {
    e.preventDefault()
    if (!licensePlate.trim()) return
    setAddError('')
    try {
      await api.addVehicle(licensePlate.trim().toUpperCase())
      setLicensePlate('')
      fetchVehicles()
    } catch (err) {
      setAddError(err.message || 'Failed to add vehicle')
    }
  }

  const handleDelete = async (id) => {
    try {
      await api.deleteVehicle(id)
      fetchVehicles()
    } catch (err) {
      setError(err.message || 'Failed to delete vehicle')
    }
  }

  return (
    <Box>
      <Typography variant="h4" sx={{ mb: 3, fontWeight: 700, color: 'primary.dark' }}>
        My Vehicles
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError('')}>
          {error}
        </Alert>
      )}

      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Typography variant="h6" sx={{ mb: 2, fontWeight: 600 }}>
            Add Vehicle
          </Typography>

          {addError && (
            <Alert severity="error" sx={{ mb: 2 }} onClose={() => setAddError('')}>
              {addError}
            </Alert>
          )}

          <Box component="form" onSubmit={handleAdd} sx={{ display: 'flex', gap: 2, alignItems: 'flex-start' }}>
            <TextField
              label="License Plate"
              value={licensePlate}
              onChange={(e) => setLicensePlate(e.target.value)}
              placeholder="e.g. BG-1234-AB"
              required
              sx={{ flexGrow: 1 }}
            />
            <Button type="submit" variant="contained" size="large" sx={{ minWidth: 100, height: 40 }}>
              Add
            </Button>
          </Box>
        </CardContent>
      </Card>

      {loading ? (
        <Typography color="text.secondary">Loading vehicles...</Typography>
      ) : vehicles.length === 0 ? (
        <Card>
          <CardContent>
            <Typography color="text.secondary">
              No vehicles registered. Add one above to start parking.
            </Typography>
          </CardContent>
        </Card>
      ) : (
        <Paper>
          <List>
            {vehicles.map((vehicle, index) => (
              <ListItem
                key={vehicle.id}
                divider={index < vehicles.length - 1}
                secondaryAction={
                  <IconButton edge="end" onClick={() => handleDelete(vehicle.id)} title="Delete vehicle">
                    <Typography variant="body2" color="error" sx={{ fontWeight: 600 }}>
                      Delete
                    </Typography>
                  </IconButton>
                }
              >
                <ListItemText
                  primary={vehicle.licensePlate}
                  primaryTypographyProps={{ fontWeight: 600, fontFamily: 'monospace', fontSize: 16 }}
                />
              </ListItem>
            ))}
          </List>
        </Paper>
      )}
    </Box>
  )
}
