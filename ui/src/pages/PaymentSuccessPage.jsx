import { useSearchParams, Link as RouterLink } from 'react-router-dom'
import Box from '@mui/material/Box'
import Card from '@mui/material/Card'
import CardContent from '@mui/material/CardContent'
import Typography from '@mui/material/Typography'
import Button from '@mui/material/Button'
import CheckCircleOutlinedIcon from '@mui/icons-material/CheckCircleOutlined'

export default function PaymentSuccessPage() {
  const [searchParams] = useSearchParams()
  const orderId = searchParams.get('orderId')

  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}>
      <Card sx={{ maxWidth: 480, width: '100%', textAlign: 'center' }}>
        <CardContent sx={{ p: 5 }}>
          <CheckCircleOutlinedIcon sx={{ fontSize: 72, color: 'success.main', mb: 2 }} />
          <Typography variant="h4" sx={{ fontWeight: 700, color: 'primary.dark', mb: 1 }}>
            Payment Successful!
          </Typography>
          <Typography variant="body1" color="text.secondary" sx={{ mb: 1 }}>
            Your parking session is now active.
          </Typography>
          {orderId && (
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
              Order ID: {orderId}
            </Typography>
          )}
          <Button
            variant="contained"
            component={RouterLink}
            to="/sessions"
            size="large"
            sx={{ mt: 2 }}
          >
            View My Sessions
          </Button>
        </CardContent>
      </Card>
    </Box>
  )
}
