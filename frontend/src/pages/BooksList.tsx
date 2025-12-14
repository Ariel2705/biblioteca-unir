import React, { useEffect, useState } from 'react'
import { listBooks, searchBooks, deleteBook } from '../services/bookService'
import { TextField, Button, List, ListItem, ListItemText, IconButton, Typography, Box, Divider, Alert } from '@mui/material'
import DeleteIcon from '@mui/icons-material/Delete'
import { useAuth } from '../hooks/useAuth'

export default function BooksList(){
  const [books, setBooks] = useState<any[]>([])
  const [q, setQ] = useState('')
  const { user } = useAuth()
  const [serverError, setServerError] = useState<string | null>(null)

  useEffect(()=>{
    load()
  },[])

  function load(){
    listBooks().then(r=>setBooks(r.data.content || r.data))
  }

  function onSearch(){
    if (!q) return load()
    searchBooks(q).then(r=>setBooks(r.data.content || r.data))
  }

  function onDelete(id:number){
    if (!confirm('Are you sure you want to delete this book?')) return
    deleteBook(id).then(()=>load()).catch(err=>{
      setServerError(err?.response?.data || 'Delete failed')
    })
  }

  return (
    <Box>
      <Typography variant="h4" gutterBottom>Books</Typography>
      <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
        <TextField value={q} onChange={e=>setQ(e.target.value)} placeholder="Search..." fullWidth />
        <Button variant="contained" onClick={onSearch}>Search</Button>
      </Box>
      <Divider sx={{ mb: 2 }} />
      {serverError && <Alert severity="error" sx={{ mb: 2 }}>{serverError}</Alert>}
      <List>
        {books.map(b=> (
          <ListItem key={b.id} secondaryAction={
            user?.role === 'ADMIN' ? (
              <IconButton edge="end" aria-label="delete" onClick={()=>onDelete(b.id)}><DeleteIcon /></IconButton>
            ) : undefined
          }>
            <ListItemText primary={b.title} secondary={b.isbn} />
          </ListItem>
        ))}
      </List>
    </Box>
  )
}
