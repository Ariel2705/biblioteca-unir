import React from 'react'
import { Routes, Route, Link as RouterLink } from 'react-router-dom'
import { CssBaseline, AppBar, Toolbar, Typography, Button, Box, Container } from '@mui/material'
import BooksList from './pages/BooksList'
import BookForm from './pages/BookForm'
import UsersList from './pages/UsersList'
import UserForm from './pages/UserForm'
import LoanForm from './pages/LoanForm'
import History from './pages/History'
import Login from './pages/Login'
import Register from './pages/Register'
import ProtectedRoute from './components/ProtectedRoute'
import { useAuth } from './hooks/useAuth'

export default function App() {
  const { user, logout } = useAuth()
  return (
    <>
      <CssBaseline />
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
            Biblioteca Digital
          </Typography>
          <Button color="inherit" component={RouterLink} to="/">Books</Button>
          <Button color="inherit" component={RouterLink} to="/books/new">New Book</Button>
          <Button color="inherit" component={RouterLink} to="/users">Users</Button>
          <Button color="inherit" component={RouterLink} to="/loans/new">New Loan</Button>
          <Button color="inherit" component={RouterLink} to="/history">History</Button>
          {user ? (
            <Button color="inherit" onClick={() => logout()}>Logout ({user.username})</Button>
          ) : (
            <>
              <Button color="inherit" component={RouterLink} to="/login">Login</Button>
              <Button color="inherit" component={RouterLink} to="/register">Register</Button>
            </>
          )}
        </Toolbar>
      </AppBar>

      <Container sx={{ mt: 4 }}>
        <Routes>
          <Route path="/" element={<BooksList/>} />
          <Route path="/books/new" element={<ProtectedRoute><BookForm/></ProtectedRoute>} />
          <Route path="/books/:id/edit" element={<ProtectedRoute><BookForm/></ProtectedRoute>} />
          <Route path="/users" element={<UsersList/>} />
          <Route path="/users/new" element={<UserForm/>} />
          <Route path="/loans/new" element={<ProtectedRoute><LoanForm/></ProtectedRoute>} />
          <Route path="/history" element={<ProtectedRoute><History/></ProtectedRoute>} />
          <Route path="/login" element={<Login/>} />
          <Route path="/register" element={<Register/>} />
        </Routes>
      </Container>
    </>
  )
}
