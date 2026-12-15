import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Box from '@mui/material/Box'
import Typography from '@mui/material/Typography'
import Button from '@mui/material/Button'
import Alert from '@mui/material/Alert'
import Chip from '@mui/material/Chip'
import Table from '@mui/material/Table'
import TableBody from '@mui/material/TableBody'
import TableCell from '@mui/material/TableCell'
import TableContainer from '@mui/material/TableContainer'
import TableHead from '@mui/material/TableHead'
import TableRow from '@mui/material/TableRow'
import Paper from '@mui/material/Paper'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import * as api from '../api.js'

const STATUS_COLORS = {
  ACTIVE: 'success',
  PENDING_PAYMENT: 'warning',
  EXPIRED: 'default',
  CANCELLED: 'error',
  COMPLETED: 'info',
}

function formatDateTime(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

function formatDuration(minutes) {
  if (minutes == null) return '-'
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  if (h === 0) return `${m}min`
  if (m === 0) return `${h}h`
  return `${h}h ${m}min`
}

function formatAmount(amount) {
  if (amount == null) return '-'
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'RSD',
    minimumFractionDigits: 2,
  }).format(amount)
}

export default function SessionsPage() {
  const [sessions, setSessions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    api
      .getSessions()
      .then((data) => setSessions(data || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  const handleRetryPayment = async (sessionId) => {
    try {
      setError('')
      const result = await api.retryPayment(sessionId)
      if (result.paymentUrl) {
        window.location.href = result.paymentUrl
      }
    } catch (err) {
      setError(err.message || 'Failed to retry payment')
    }
  }

  return (
    <Box>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4" sx={{ fontWeight: 700, color: 'primary.dark' }}>
          Parking Sessions
        </Typography>
        <Button variant="contained" onClick={() => navigate('/sessions/new')}>
          Start New Session
        </Button>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {loading ? (
        <Typography color="text.secondary">Loading sessions...</Typography>
      ) : sessions.length === 0 ? (
        <Card>
          <CardContent>
            <Typography color="text.secondary">
              No parking sessions yet. Start one by clicking the button above.
            </Typography>
          </CardContent>
        </Card>
      ) : (
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{ textAlign: 'left' }}>Zone</TableCell>
                <TableCell sx={{ textAlign: 'left' }}>Vehicle</TableCell>
                <TableCell sx={{ textAlign: 'center' }}>Status</TableCell>
                <TableCell>Duration</TableCell>
                <TableCell>Amount</TableCell>
                <TableCell>Start</TableCell>
                <TableCell>End</TableCell>
                <TableCell sx={{ textAlign: 'center' }}>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {sessions.map((session) => (
                <TableRow key={session.id}>
                  <TableCell sx={{ textAlign: 'left' }}>{session.zoneName || '-'}</TableCell>
                  <TableCell sx={{ textAlign: 'left', fontFamily: 'monospace' }}>
                    {session.licensePlate || '-'}
                  </TableCell>
                  <TableCell sx={{ textAlign: 'center' }}>
                    <Chip
                      label={session.status}
                      color={STATUS_COLORS[session.status] || 'default'}
                      size="small"
                    />
                  </TableCell>
                  <TableCell>{formatDuration(session.durationMinutes)}</TableCell>
                  <TableCell>{formatAmount(session.totalPrice)}</TableCell>
                  <TableCell>{formatDateTime(session.startTime)}</TableCell>
                  <TableCell>{formatDateTime(session.endTime)}</TableCell>
                  <TableCell sx={{ textAlign: 'center' }}>
                    {session.status === 'PENDING_PAYMENT' && (
                      <Button
                        variant="contained"
                        size="small"
                        onClick={() => handleRetryPayment(session.id)}
                      >
                        Pay
                      </Button>
                    )}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Box>
  )
}
