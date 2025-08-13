import React, { useState, useEffect } from 'react';
import {
  Box,
  Typography,
  Button,
  TextField,
  Card,
  CardContent,
  Grid,
  Chip,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  CircularProgress,
  Alert,
  Paper
} from '@mui/material';
import {
  Add,
  Search,
  Edit,
  Delete,
  CheckCircle,
  Cancel,
  Schedule,
  QrCode,
  PlayArrow,
  Stop,
  Warning
} from '@mui/icons-material';
import { DataGrid, GridColDef } from '@mui/x-data-grid';
import { useAuth } from '../contexts/AuthContext';
import { useSnackbar } from '../contexts/SnackbarContext';
import axios from 'axios';

interface Token {
  id: number;
  tokenNumber: string;
  bookingDate: string;
  bookingTime: string;
  estimatedWaitTime: number;
  status: string;
  notes: string;
  venue: {
    id: number;
    venueName: string;
  };
  user: {
    id: number;
    fullName: string;
  };
  createdAt: string;
  updatedAt: string;
}

interface Venue {
  id: number;
  venueName: string;
  status: string;
}

const Tokens: React.FC = () => {
  const [tokens, setTokens] = useState<Token[]>([]);
  const [venues, setVenues] = useState<Venue[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [openDialog, setOpenDialog] = useState(false);
  const [selectedToken, setSelectedToken] = useState<Token | null>(null);
  const [formData, setFormData] = useState({
    venueId: '',
    bookingDate: '',
    bookingTime: '',
    notes: ''
  });
  const [paginationModel, setPaginationModel] = useState({ page: 0, pageSize: 10 });

  const { user } = useAuth();
  const { showSnackbar } = useSnackbar();

  useEffect(() => {
    fetchTokens();
    fetchVenues();
  }, []);

  const fetchTokens = async () => {
    try {
      setLoading(true);
      const response = await axios.get('/api/tokens');
      setTokens(response.data.data || []);
    } catch (error: any) {
      showSnackbar('Failed to fetch tokens', 'error');
    } finally {
      setLoading(false);
    }
  };

  const fetchVenues = async () => {
    try {
      const response = await axios.get('/api/venues/approved');
      setVenues(response.data.data || []);
    } catch (error: any) {
      showSnackbar('Failed to fetch venues', 'error');
    }
  };

  const handleBookToken = () => {
    setSelectedToken(null);
    setFormData({
      venueId: '',
      bookingDate: '',
      bookingTime: '',
      notes: ''
    });
    setOpenDialog(true);
  };

  const handleEditToken = (token: Token) => {
    setSelectedToken(token);
    setFormData({
      venueId: token.venue.id.toString(),
      bookingDate: token.bookingDate,
      bookingTime: token.bookingTime,
      notes: token.notes
    });
    setOpenDialog(true);
  };

  const handleDeleteToken = async (tokenId: number) => {
    if (window.confirm('Are you sure you want to delete this token?')) {
      try {
        await axios.delete(`/api/tokens/${tokenId}`);
        showSnackbar('Token deleted successfully', 'success');
        fetchTokens();
      } catch (error: any) {
        showSnackbar('Failed to delete token', 'error');
      }
    }
  };

  const handleSubmit = async () => {
    try {
      if (selectedToken) {
        await axios.put(`/api/tokens/${selectedToken.id}`, formData);
        showSnackbar('Token updated successfully', 'success');
      } else {
        await axios.post('/api/tokens/book', formData);
        showSnackbar('Token booked successfully', 'success');
      }
      setOpenDialog(false);
      fetchTokens();
    } catch (error: any) {
      showSnackbar('Failed to save token', 'error');
    }
  };

  const handleStatusUpdate = async (tokenId: number, newStatus: string) => {
    try {
      await axios.put(`/api/tokens/${tokenId}/status`, { status: newStatus });
      showSnackbar(`Token status updated to ${newStatus}`, 'success');
      fetchTokens();
    } catch (error: any) {
      showSnackbar('Failed to update token status', 'error');
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'COMPLETED':
        return 'success';
      case 'ACTIVE':
        return 'info';
      case 'PENDING':
        return 'warning';
      case 'CANCELLED':
        return 'error';
      case 'NO_SHOW':
        return 'default';
      default:
        return 'default';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'COMPLETED':
        return <CheckCircle color="success" />;
      case 'ACTIVE':
        return <PlayArrow color="info" />;
      case 'PENDING':
        return <Schedule color="warning" />;
      case 'CANCELLED':
        return <Cancel color="error" />;
      case 'NO_SHOW':
        return <Warning color="action" />;
      default:
        return <Schedule color="action" />;
    }
  };

  const columns: GridColDef[] = [
    {
      field: 'tokenNumber',
      headerName: 'Token #',
      width: 120,
      renderCell: (params) => (
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <QrCode fontSize="small" />
          {params.value}
        </Box>
      ),
    },
    {
      field: 'venue.venueName',
      headerName: 'Venue',
      flex: 1,
      minWidth: 200,
      valueGetter: (params) => params.row.venue?.venueName || '',
    },
    {
      field: 'user.fullName',
      headerName: 'Customer',
      flex: 1,
      minWidth: 150,
      valueGetter: (params) => params.row.user?.fullName || '',
    },
    {
      field: 'bookingDate',
      headerName: 'Date',
      width: 120,
      valueGetter: (params) => new Date(params.value).toLocaleDateString(),
    },
    {
      field: 'bookingTime',
      headerName: 'Time',
      width: 100,
    },
    {
      field: 'estimatedWaitTime',
      headerName: 'Wait Time',
      width: 120,
      renderCell: (params) => `${params.value} min`,
    },
    {
      field: 'status',
      headerName: 'Status',
      width: 150,
      renderCell: (params) => (
        <Chip
          icon={getStatusIcon(params.value)}
          label={params.value}
          color={getStatusColor(params.value) as any}
          size="small"
        />
      ),
    },
    {
      field: 'actions',
      headerName: 'Actions',
      width: 200,
      sortable: false,
      renderCell: (params) => (
        <Box>
          <IconButton
            size="small"
            onClick={() => handleEditToken(params.row)}
            color="primary"
          >
            <Edit />
          </IconButton>
          {params.row.status === 'PENDING' && (
            <IconButton
              size="small"
              onClick={() => handleStatusUpdate(params.row.id, 'ACTIVE')}
              color="success"
            >
              <PlayArrow />
            </IconButton>
          )}
          {params.row.status === 'ACTIVE' && (
            <IconButton
              size="small"
              onClick={() => handleStatusUpdate(params.row.id, 'COMPLETED')}
              color="success"
            >
              <CheckCircle />
            </IconButton>
          )}
          <IconButton
            size="small"
            onClick={() => handleDeleteToken(params.row.id)}
            color="error"
          >
            <Delete />
          </IconButton>
        </Box>
      ),
    },
  ];

  const filteredTokens = tokens.filter(token =>
    token.tokenNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
    token.venue?.venueName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    token.user?.fullName.toLowerCase().includes(searchTerm.toLowerCase())
  );

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
        <CircularProgress size={60} />
      </Box>
    );
  }

  return (
    <Box>
      <Box sx={{ mb: 4, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Box>
          <Typography variant="h4" gutterBottom>
            Token Management
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Manage queue tokens and track their status
          </Typography>
        </Box>
        <Button
          variant="contained"
          startIcon={<Add />}
          onClick={handleBookToken}
        >
          Book Token
        </Button>
      </Box>

      <Card>
        <CardContent>
          <Box sx={{ mb: 3 }}>
            <TextField
              fullWidth
              placeholder="Search tokens..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              InputProps={{
                startAdornment: <Search sx={{ mr: 1, color: 'text.secondary' }} />
              }}
            />
          </Box>

          <DataGrid
            rows={filteredTokens}
            columns={columns}
            pagination
            paginationModel={paginationModel}
            onPaginationModelChange={setPaginationModel}
            pageSizeOptions={[10, 25, 50]}
            disableRowSelectionOnClick
            autoHeight
            sx={{
              '& .MuiDataGrid-cell:focus': {
                outline: 'none',
              },
            }}
          />
        </CardContent>
      </Card>

      {/* Book/Edit Token Dialog */}
      <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="md" fullWidth>
        <DialogTitle>
          {selectedToken ? 'Edit Token' : 'Book New Token'}
        </DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12} sm={6}>
              <FormControl fullWidth required>
                <InputLabel>Venue</InputLabel>
                <Select
                  value={formData.venueId}
                  onChange={(e) => setFormData({ ...formData, venueId: e.target.value })}
                  label="Venue"
                >
                  {venues.map((venue) => (
                    <MenuItem key={venue.id} value={venue.id}>
                      {venue.venueName}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Booking Date"
                type="date"
                value={formData.bookingDate}
                onChange={(e) => setFormData({ ...formData, bookingDate: e.target.value })}
                required
                InputLabelProps={{
                  shrink: true,
                }}
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Booking Time"
                type="time"
                value={formData.bookingTime}
                onChange={(e) => setFormData({ ...formData, bookingTime: e.target.value })}
                required
                InputLabelProps={{
                  shrink: true,
                }}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Notes"
                multiline
                rows={3}
                value={formData.notes}
                onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
                placeholder="Any special requirements or notes..."
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDialog(false)}>Cancel</Button>
          <Button onClick={handleSubmit} variant="contained">
            {selectedToken ? 'Update' : 'Book Token'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default Tokens;
