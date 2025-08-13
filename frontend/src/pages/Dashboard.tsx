import React, { useState, useEffect } from 'react';
import {
  Box,
  Grid,
  Card,
  CardContent,
  Typography,
  Button,
  Chip,
  CircularProgress,
  Paper,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Divider
} from '@mui/material';
import {
  Business,
  QrCode,
  People,
  TrendingUp,
  Add,
  Schedule,
  CheckCircle,
  Warning,
  Error
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useSnackbar } from '../contexts/SnackbarContext';
import axios from 'axios';

interface DashboardStats {
  totalVenues: number;
  totalTokens: number;
  totalUsers: number;
  pendingTokens: number;
  activeTokens: number;
  completedTokens: number;
}

interface RecentActivity {
  id: number;
  type: string;
  description: string;
  timestamp: string;
  status: string;
}

const Dashboard: React.FC = () => {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [recentActivity, setRecentActivity] = useState<RecentActivity[]>([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  const { showSnackbar } = useSnackbar();
  const navigate = useNavigate();

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      
      // Fetch statistics
      const statsResponse = await axios.get('/api/venues/stats');
      const tokensResponse = await axios.get('/api/tokens/stats');
      
      // Combine stats
      const combinedStats: DashboardStats = {
        totalVenues: statsResponse.data.data?.totalVenues || 0,
        totalTokens: tokensResponse.data.data?.totalTokens || 0,
        totalUsers: statsResponse.data.data?.totalUsers || 0,
        pendingTokens: tokensResponse.data.data?.pendingTokens || 0,
        activeTokens: tokensResponse.data.data?.activeTokens || 0,
        completedTokens: tokensResponse.data.data?.completedTokens || 0,
      };
      
      setStats(combinedStats);
      
      // Fetch recent activity (mock data for now)
      const mockActivity: RecentActivity[] = [
        {
          id: 1,
          type: 'token',
          description: 'New token booked for Central Bank',
          timestamp: new Date().toISOString(),
          status: 'pending'
        },
        {
          id: 2,
          type: 'venue',
          description: 'Venue "City Mall" approved',
          timestamp: new Date(Date.now() - 3600000).toISOString(),
          status: 'completed'
        },
        {
          id: 3,
          type: 'token',
          description: 'Token #123 completed',
          timestamp: new Date(Date.now() - 7200000).toISOString(),
          status: 'completed'
        }
      ];
      
      setRecentActivity(mockActivity);
    } catch (error: any) {
      showSnackbar('Failed to load dashboard data', 'error');
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'completed':
        return 'success';
      case 'pending':
        return 'warning';
      case 'active':
        return 'info';
      default:
        return 'default';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'completed':
        return <CheckCircle color="success" />;
      case 'pending':
        return <Schedule color="warning" />;
      case 'active':
        return <TrendingUp color="info" />;
      default:
        return <Warning color="error" />;
    }
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
        <CircularProgress size={60} />
      </Box>
    );
  }

  return (
    <Box>
      <Box sx={{ mb: 4 }}>
        <Typography variant="h4" gutterBottom>
          Welcome back, {user?.fullName}!
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Here's what's happening with your Queue Token Management System
        </Typography>
      </Box>

      {/* Statistics Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Total Venues
                  </Typography>
                  <Typography variant="h4">
                    {stats?.totalVenues || 0}
                  </Typography>
                </Box>
                <Business sx={{ fontSize: 40, color: 'primary.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Total Tokens
                  </Typography>
                  <Typography variant="h4">
                    {stats?.totalTokens || 0}
                  </Typography>
                </Box>
                <QrCode sx={{ fontSize: 40, color: 'secondary.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Active Tokens
                  </Typography>
                  <Typography variant="h4">
                    {stats?.activeTokens || 0}
                  </Typography>
                </Box>
                <TrendingUp sx={{ fontSize: 40, color: 'success.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={3}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <Box>
                  <Typography color="textSecondary" gutterBottom>
                    Total Users
                  </Typography>
                  <Typography variant="h4">
                    {stats?.totalUsers || 0}
                  </Typography>
                </Box>
                <People sx={{ fontSize: 40, color: 'info.main' }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Quick Actions */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        <Grid item xs={12} md={6}>
          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              Quick Actions
            </Typography>
            <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
              <Button
                variant="contained"
                startIcon={<Add />}
                onClick={() => navigate('/venues')}
                fullWidth
              >
                Manage Venues
              </Button>
              <Button
                variant="outlined"
                startIcon={<QrCode />}
                onClick={() => navigate('/tokens')}
                fullWidth
              >
                View Tokens
              </Button>
              {user?.role === 'ROOT_ADMIN' && (
                <Button
                  variant="outlined"
                  startIcon={<People />}
                  onClick={() => navigate('/users')}
                  fullWidth
                >
                  Manage Users
                </Button>
              )}
            </Box>
          </Paper>
        </Grid>

        <Grid item xs={12} md={6}>
          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              Token Status Overview
            </Typography>
            <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Typography>Pending Tokens</Typography>
                <Chip label={stats?.pendingTokens || 0} color="warning" />
              </Box>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Typography>Active Tokens</Typography>
                <Chip label={stats?.activeTokens || 0} color="info" />
              </Box>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Typography>Completed Tokens</Typography>
                <Chip label={stats?.completedTokens || 0} color="success" />
              </Box>
            </Box>
          </Paper>
        </Grid>
      </Grid>

      {/* Recent Activity */}
      <Paper sx={{ p: 3 }}>
        <Typography variant="h6" gutterBottom>
          Recent Activity
        </Typography>
        <List>
          {recentActivity.map((activity, index) => (
            <React.Fragment key={activity.id}>
              <ListItem>
                <ListItemIcon>
                  {getStatusIcon(activity.status)}
                </ListItemIcon>
                <ListItemText
                  primary={activity.description}
                  secondary={new Date(activity.timestamp).toLocaleString()}
                />
                <Chip
                  label={activity.status}
                  color={getStatusColor(activity.status) as any}
                  size="small"
                />
              </ListItem>
              {index < recentActivity.length - 1 && <Divider />}
            </React.Fragment>
          ))}
        </List>
      </Paper>
    </Box>
  );
};

export default Dashboard;
