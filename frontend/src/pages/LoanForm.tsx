import React, { useEffect, useState } from 'react'
import { listUsers } from '../services/userService'
import { listBooks } from '../services/bookService'
import { createLoan } from '../services/loanService'
import { useNavigate } from 'react-router-dom'
import { Container, Box, TextField, MenuItem, Button, Typography, Alert } from '@mui/material'

export default function LoanForm(){
  const [users, setUsers] = useState<any[]>([])
  const [books, setBooks] = useState<any[]>([])
  const [userId, setUserId] = useState<number | ''>('')
  const [bookId, setBookId] = useState<number | ''>('')
  const [due, setDue] = useState('')
  const nav = useNavigate()
  const [errors, setErrors] = useState<Record<string,string>>({})
  const [serverError, setServerError] = useState<string | null>(null)

  useEffect(()=>{
    listUsers().then(r=>setUsers(r.data.content || r.data))
    listBooks().then(r=>setBooks(r.data.content || r.data))
  }, [])

  useEffect(()=>{
    if (!due) {
      const dt = new Date()
      dt.setDate(dt.getDate() + 14)
      const pad = (n:number)=>n.toString().padStart(2,'0')
      const formatted = `${dt.getFullYear()}-${pad(dt.getMonth()+1)}-${pad(dt.getDate())}T${pad(dt.getHours())}:${pad(dt.getMinutes())}`
      setDue(formatted)
    }
  }, [])

  function onSubmit(e:any){
    e.preventDefault()
    const fieldErrors: Record<string,string> = {}
    if (!userId) fieldErrors.userId = 'User is required'
    if (!bookId) fieldErrors.bookId = 'Book is required'
    if (!due) fieldErrors.due = 'Due date is required'
    else if (!/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2})?$/.test(due)) fieldErrors.due = 'Invalid datetime format'
    setErrors(fieldErrors)
    if (Object.keys(fieldErrors).length) return

    // ensure seconds are present for backend LocalDateTime.parse
    let dueToSend = due
    if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(due)) dueToSend = due + ':00'

    createLoan(Number(userId), Number(bookId), dueToSend).then(()=>nav('/history')).catch(err=>{
      const data = err?.response?.data
      if (data && typeof data === 'string') setServerError(data)
      else if (data && typeof data === 'object') setErrors(data)
      else setServerError('Create loan failed')
    })
  }

  return (
    <Container maxWidth="sm">
      <Box sx={{ mt: 4 }}>
        <Typography variant="h5" gutterBottom>New Loan</Typography>
        {serverError && <Alert severity="error" sx={{ mb: 2 }}>{serverError}</Alert>}
        <form onSubmit={onSubmit}>
          <TextField data-cy="user-select" select fullWidth label="User" value={userId} onChange={e=>setUserId(Number(e.target.value))} sx={{ mb: 2 }} helperText={errors.userId} error={!!errors.userId}>
            <MenuItem value="">Select</MenuItem>
            {users.map(u=> <MenuItem key={u.id} value={u.id}>{u.username}</MenuItem>)}
          </TextField>

          <TextField data-cy="book-select" select fullWidth label="Book" value={bookId} onChange={e=>setBookId(Number(e.target.value))} sx={{ mb: 2 }} helperText={errors.bookId} error={!!errors.bookId}>
            <MenuItem value="">Select</MenuItem>
            {books.map(b=> <MenuItem key={b.id} value={b.id}>{b.title}</MenuItem>)}
          </TextField>

          <TextField fullWidth type="datetime-local" label="Due Date" InputLabelProps={{ shrink: true }} value={due} onChange={e=>setDue(e.target.value)} sx={{ mb: 2 }} helperText={errors.due || 'Select date and time'} error={!!errors.due} />

          <Button variant="contained" type="submit">Create Loan</Button>
        </form>
      </Box>
    </Container>
  )
}
