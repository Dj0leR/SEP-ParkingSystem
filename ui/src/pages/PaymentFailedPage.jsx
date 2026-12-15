import { Link as RouterLink } from 'react-router-dom'
import Box from '@mui/material/Box'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import Typography from '@mui/material/Typography'
import Button from '@mui/material/Button'
import CancelOutlinedIcon from '@mui/icons-material/CancelOutlined'


export default function PaymentFailedPage() {
  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}>
      <Card sx={{ maxWidth: 480, width: '100%', textAlign: 'center' }}>
        <CardContent sx={{ p: 5 }}>
          <CancelOutlinedIcon sx={{ fontSize: 72, color: 'error.main', mb: 2 }} />
          <Typography variant="h4" sx={{ fontWeight: 700, color: 'error.main', mb: 1 }}>
            Payment Failed
          </Typography>
          <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
            Your payment could not be processed. Please try again.
          </Typography>
          <Button
            variant="contained"
            component={RouterLink}
            to="/zones"
            size="large"
          >
            Try Again
          </Button>
        </CardContent>
      </Card>
    </Box>
  )
}
