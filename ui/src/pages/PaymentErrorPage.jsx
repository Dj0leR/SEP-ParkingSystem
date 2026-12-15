import { Link as RouterLink } from 'react-router-dom'
import Box from '@mui/material/Box'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import Typography from '@mui/material/Typography'
import Button from '@mui/material/Button'
import ErrorOutlinedIcon from '@mui/icons-material/ErrorOutlined'

export default function PaymentErrorPage() {
  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}>
      <Card sx={{ maxWidth: 480, width: '100%', textAlign: 'center' }}>
        <CardContent sx={{ p: 5 }}>
          <ErrorOutlinedIcon sx={{ fontSize: 72, color: 'warning.main', mb: 2 }} />
          <Typography variant="h4" sx={{ fontWeight: 700, color: 'primary.dark', mb: 1 }}>
            Payment Error
          </Typography>
          <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
            An unexpected error occurred during payment processing. Your session was not started.
            Please try again later or contact support.
          </Typography>
          <Button
            variant="contained"
            component={RouterLink}
            to="/zones"
            size="large"
          >
            Back to Zones
          </Button>
        </CardContent>
      </Card>
    </Box>
  )
}
