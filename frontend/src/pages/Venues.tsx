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
  Alert
} from '@mui/material';
import {
  Add,
  Search,
  Edit,
  Delete,
  CheckCircle,
  Cancel,
  Warning,
  Business
} from '@mui/icons-material';
import { DataGrid, GridColDef, GridValueGetterParams } from '@mui/x-data-grid';
import { useAuth } from '../contexts/AuthContext';
import { useSnackbar } from '../contexts/SnackbarContext';
import axios from 'axios';

interface Venue {
  id: number;
  venueName: string;
  description: string;
  address: string;
  phoneNumber: string;
  email: string;
  capacity: number;
  operatingHours: string;
  status: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

const Venues: React.FC = () => {
  const [venues, setVenues] = useState<Venue[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [openDialog, setOpenDialog] = useState(false);
  const [selectedVenue, setSelectedVenue] = useState<Venue | null>(null);
  const [formData, setFormData] = useState({
    venueName: '',
    description: '',
    address: '',
    phoneNumber: '',
    email: '',
    capacity: '',
    operatingHours: ''
  });
  const [paginationModel, setPaginationModel] = useState({ page: 0, pageSize: 10 });

  const { user } = useAuth();
  const { showSnackbar } = useSnackbar();

  useEffect(() => {
    fetchVenues();
  }, []);

  const fetchVenues = async () => {
    try {
      setLoading(true);
      const response = await axios.get('/api/venues');
      setVenues(response.data.data || []);
    } catch (error: any) {
      showSnackbar('Failed to fetch venues', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleAddVenue = () => {
    setSelectedVenue(null);
    setFormData({
      venueName: '',
      description: '',
      address: '',
      phoneNumber: '',
      email: '',
      capacity: '',
      operatingHours: ''
    });
    setOpenDialog(true);
  };

  const handleEditVenue = (venue: Venue) => {
    setSelectedVenue(venue);
    setFormData({
      venueName: venue.venueName,
      description: venue.description,
      address: venue.address,
      phoneNumber: venue.phoneNumber,
      email: venue.email,
      capacity: venue.capacity.toString(),
      operatingHours: venue.operatingHours
    });
    setOpenDialog(true);
  };

  const handleDeleteVenue = async (venueId: number) => {
    if (window.confirm('Are you sure you want to delete this venue?')) {
      try {
        await axios.delete(`/api/venues/${venueId}`);
        showSnackbar('Venue deleted successfully', 'success');
        fetchVenues();
      } catch (error: any) {
        showSnackbar('Failed to delete venue', 'error');
      }
    }
  };

  const handleSubmit = async () => {
    try {
      if (selectedVenue) {
        await axios.put(`/api/venues/${selectedVenue.id}`, formData);
        showSnackbar('Venue updated successfully', 'success');
      } else {
        await axios.post('/api/venues', formData);
        showSnackbar('Venue created successfully', 'success');
      }
      setOpenDialog(false);
      fetchVenues();
    } catch (error: any) {
      showSnackbar('Failed to save venue', 'error');
    }
  };

  const handleApproveVenue = async (venueId: number) => {
    try {
      await axios.post(`/api/venues/${venueId}/approve`);
      showSnackbar('Venue approved successfully', 'success');
      fetchVenues();
    } catch (error: any) {
      showSnackbar('Failed to approve venue', 'error');
    }
  };

  const handleRejectVenue = async (venueId: number) => {
    try {
      await axios.post(`/api/venues/${venueId}/reject`);
      showSnackbar('Venue rejected successfully', 'success');
      fetchVenues();
    } catch (error: any) {
      showSnackbar('Failed to reject venue', 'error');
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'APPROVED':
        return 'success';
      case 'PENDING':
        return 'warning';
      case 'REJECTED':
        return 'error';
      case 'SUSPENDED':
        return 'default';
      default:
        return 'default';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'APPROVED':
        return <CheckCircle color="success" />;
      case 'PENDING':
        return <Warning color="warning" />;
      case 'REJECTED':
        return <Cancel color="error" />;
      default:
        return <Warning color="action" />;
    }
  };

  const columns: GridColDef[] = [
    {
      field: 'venueName',
      headerName: 'Venue Name',
      flex: 1,
      minWidth: 200,
    },
    {
      field: 'address',
      headerName: 'Address',
      flex: 1,
      minWidth: 200,
    },
    {
      field: 'capacity',
      headerName: 'Capacity',
      width: 100,
      type: 'number',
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
      field: 'phoneNumber',
      headerName: 'Phone',
      width: 150,
    },
    {
      field: 'email',
      headerName: 'Email',
      flex: 1,
      minWidth: 200,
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
            onClick={() => handleEditVenue(params.row)}
            color="primary"
          >
            <Edit />
          </IconButton>
          {user?.role === 'ROOT_ADMIN' && params.row.status === 'PENDING' && (
            <>
              <IconButton
                size="small"
                onClick={() => handleApproveVenue(params.row.id)}
                color="success"
              >
                <CheckCircle />
              </IconButton>
              <IconButton
                size="small"
                onClick={() => handleRejectVenue(params.row.id)}
                color="error"
              >
                <Cancel />
              </IconButton>
            </>
          )}
          <IconButton
            size="small"
            onClick={() => handleDeleteVenue(params.row.id)}
            color="error"
          >
            <Delete />
          </IconButton>
        </Box>
      ),
    },
  ];

  const filteredVenues = venues.filter(venue =>
    venue.venueName.toLowerCase().includes(searchTerm.toLowerCase()) ||
    venue.address.toLowerCase().includes(searchTerm.toLowerCase()) ||
    venue.email.toLowerCase().includes(searchTerm.toLowerCase())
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
            Venues Management
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Manage and monitor all venues in the system
          </Typography>
        </Box>
        <Button
          variant="contained"
          startIcon={<Add />}
          onClick={handleAddVenue}
        >
          Add Venue
        </Button>
      </Box>

      <Card>
        <CardContent>
          <Box sx={{ mb: 3 }}>
            <TextField
              fullWidth
              placeholder="Search venues..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              InputProps={{
                startAdornment: <Search sx={{ mr: 1, color: 'text.secondary' }} />
              }}
            />
          </Box>

          <DataGrid
            rows={filteredVenues}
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

      {/* Add/Edit Venue Dialog */}
      <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="md" fullWidth>
        <DialogTitle>
          {selectedVenue ? 'Edit Venue' : 'Add New Venue'}
        </DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Venue Name"
                value={formData.venueName}
                onChange={(e) => setFormData({ ...formData, venueName: e.target.value })}
                required
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Email"
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                required
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Description"
                multiline
                rows={3}
                value={formData.description}
                onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Address"
                value={formData.address}
                onChange={(e) => setFormData({ ...formData, address: e.target.value })}
                required
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Phone Number"
                value={formData.phoneNumber}
                onChange={(e) => setFormData({ ...formData, phoneNumber: e.target.value })}
                required
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth
                label="Capacity"
                type="number"
                value={formData.capacity}
                onChange={(e) => setFormData({ ...formData, capacity: e.target.value })}
                required
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Operating Hours"
                value={formData.operatingHours}
                onChange={(e) => setFormData({ ...formData, operatingHours: e.target.value })}
                placeholder="e.g., 9:00 AM - 6:00 PM"
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDialog(false)}>Cancel</Button>
          <Button onClick={handleSubmit} variant="contained">
            {selectedVenue ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default Venues;
