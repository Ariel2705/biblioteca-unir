import React, { useState } from 'react'
import { register } from '../services/authService'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Container, TextField, Button, Alert, Box, Typography } from '@mui/material'

export default function Register(){
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const nav = useNavigate()

  const [errors, setErrors] = useState<Record<string,string>>({})
  const [serverError, setServerError] = useState<string | null>(null)

  const { login: setToken } = useAuth()
  function onSubmit(e:any){
    e.preventDefault()
    const fieldErrors: Record<string,string> = {}
    if (!username) fieldErrors.username = 'Username is required'
    if (!email) fieldErrors.email = 'Email is required'
    if (password.length < 6) fieldErrors.password = 'Password must be at least 6 characters'
    setErrors(fieldErrors)
    if (Object.keys(fieldErrors).length) return

    register({ username, email, password }).then(r=>{
      const token = r.data.token
      if (token) {
        setToken(token)
        nav('/')
      } else {
        setServerError('Registration succeeded but no token returned')
      }
    }).catch(err=>{
      const data = err?.response?.data
      if (data && typeof data === 'object') setErrors(data)
      else setServerError(data || 'Register failed')
    })
  }

  return (
    <Container maxWidth="sm">
      <Box sx={{ mt: 4 }}>
        <Typography variant="h5" gutterBottom>Register</Typography>
        {serverError && <Alert severity="error" sx={{ mb: 2 }}>{serverError}</Alert>}
        <form onSubmit={onSubmit}>
          <TextField fullWidth label="Username" value={username} onChange={e=>setUsername(e.target.value)} error={!!errors.username} helperText={errors.username} sx={{ mb: 2 }} />
          <TextField fullWidth label="Email" value={email} onChange={e=>setEmail(e.target.value)} error={!!errors.email} helperText={errors.email} sx={{ mb: 2 }} />
          <TextField fullWidth label="Password" type="password" value={password} onChange={e=>setPassword(e.target.value)} error={!!errors.password} helperText={errors.password} sx={{ mb: 2 }} />
          <Button variant="contained" type="submit">Register</Button>
        </form>
      </Box>
    </Container>
  )
}

