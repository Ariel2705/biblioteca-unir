import React, { useState } from 'react'
import { login } from '../services/authService'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { Container, TextField, Button, Alert, Box, Typography } from '@mui/material'

export default function Login(){
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const nav = useNavigate()
  const [errors, setErrors] = useState<Record<string,string>>({})
  const [serverError, setServerError] = useState<string | null>(null)

  const { login: setToken } = useAuth()
  function onSubmit(e:any){
    e.preventDefault()
    const fieldErrors: Record<string,string> = {}
    if (!username) fieldErrors.username = 'Username is required'
    if (!password) fieldErrors.password = 'Password is required'
    setErrors(fieldErrors)
    if (Object.keys(fieldErrors).length) return

    login(username, password).then(r=>{
      setToken(r.data.token)
      nav('/')
    }).catch(err=>{
      setServerError(err?.response?.data || 'Login failed')
    })
  }

  return (
    <Container maxWidth="sm">
      <Box sx={{ mt: 4 }}>
        <Typography variant="h5" gutterBottom>Login</Typography>
        {serverError && <Alert severity="error" sx={{ mb: 2 }}>{serverError}</Alert>}
        <form onSubmit={onSubmit}>
          <TextField fullWidth label="Username" value={username} onChange={e=>setUsername(e.target.value)} error={!!errors.username} helperText={errors.username} sx={{ mb: 2 }} />
          <TextField fullWidth label="Password" type="password" value={password} onChange={e=>setPassword(e.target.value)} error={!!errors.password} helperText={errors.password} sx={{ mb: 2 }} />
          <Button variant="contained" type="submit">Login</Button>
        </form>
      </Box>
    </Container>
  )
}
