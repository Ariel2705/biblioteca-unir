import React, { useState } from 'react'
import { Container, Box, TextField, Button, Typography } from '@mui/material'

export default function UserForm(){
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')

  function onSubmit(e:any){
    e.preventDefault()
    alert('Create user: ' + username)
  }

  return (
    <Container maxWidth="sm">
      <Box sx={{ mt: 4 }}>
        <Typography variant="h5" gutterBottom>User</Typography>
        <form onSubmit={onSubmit}>
          <TextField fullWidth label="Username" value={username} onChange={e=>setUsername(e.target.value)} sx={{ mb: 2 }} />
          <TextField fullWidth label="Email" value={email} onChange={e=>setEmail(e.target.value)} sx={{ mb: 2 }} />
          <Button variant="contained" type="submit">Save</Button>
        </form>
      </Box>
    </Container>
  )
}
