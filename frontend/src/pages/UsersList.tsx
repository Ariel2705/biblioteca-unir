import React, { useEffect, useState } from 'react'
import { listUsers } from '../services/userService'
import { List, ListItem, ListItemText, Typography, Box } from '@mui/material'

export default function UsersList(){
  const [users, setUsers] = useState<any[]>([])

  useEffect(()=>{ load() }, [])

  function load(){ listUsers().then(r=>setUsers(r.data.content || r.data)) }

  return (
    <Box>
      <Typography variant="h4" gutterBottom>Users</Typography>
      <List>
        {users.map(u=> (
          <ListItem key={u.id}>
            <ListItemText primary={u.username} secondary={u.email} />
          </ListItem>
        ))}
      </List>
    </Box>
  )
}
