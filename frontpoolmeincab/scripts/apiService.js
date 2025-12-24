const API_BASE_URL = 'http://localhost:8080/api';

const signup = (userId, password, userType) => {
  return axios.post(`${API_BASE_URL}/auth/signup`, {
    userId,
    password,
    userType
  });
};

const login = (userId, password) => {
  return axios.post(`${API_BASE_URL}/auth/login`, {
    userId,
    password
  });
};

const createTrip = (trip) => {
  return axios.post(`${API_BASE_URL}/trips`, trip);
};

const getAllTrips = () => {
  return axios.get(`${API_BASE_URL}/trips`);
};

const getTripById = (id) => {
  return axios.get(`${API_BASE_URL}/trips/${id}`);
};

const bookTrip = (userId, tripId) => {
  return axios.post(`${API_BASE_URL}/bookings`, {
    userId,
    tripId
  });
};

const getAllBookingsByUser = (userId) => {
  return axios.get(`${API_BASE_URL}/bookings/user/${userId}`);
};
