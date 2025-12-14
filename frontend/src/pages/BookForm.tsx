import React, { useState, useEffect } from 'react'
import { createBook, getBook, updateBook } from '../services/bookService'
import { useNavigate, useParams } from 'react-router-dom'
import { Container, TextField, Button, Box, Typography, Alert } from '@mui/material'

export default function BookForm(){
  const [title, setTitle] = useState('')
  const [isbn, setIsbn] = useState('')
  const nav = useNavigate()
  const [errors, setErrors] = useState<Record<string,string>>({})
  const [serverError, setServerError] = useState<string | null>(null)
  const params = useParams()
  const id = params.id ? Number(params.id) : null

  useEffect(()=>{
    if (id) {
      getBook(id).then(r=>{
        const b = r.data
        setTitle(b.title || '')
        setIsbn(b.isbn || '')
      })
    }
  }, [id])

  function onSubmit(e:any){
    e.preventDefault()
    const fieldErrors: Record<string,string> = {}
    if (!title) fieldErrors.title = 'Title is required'
    if (!isbn) fieldErrors.isbn = 'ISBN is required'
    setErrors(fieldErrors)
    if (Object.keys(fieldErrors).length) return
    const payload = { title, isbn }
    const req = id ? updateBook(id, payload) : createBook(payload)
    req.then(()=>nav('/')).catch(err=>{
      const data = err?.response?.data
      if (data && typeof data === 'object') setErrors(data)
      else setServerError(data || 'Save failed')
    })
  }

  return (
    <Container maxWidth="sm">
      <Box sx={{ mt: 4 }}>
        <Typography variant="h5" gutterBottom>{id ? 'Edit Book' : 'New Book'}</Typography>
        {serverError && <Alert severity="error" sx={{ mb: 2 }}>{serverError}</Alert>}
        <form onSubmit={onSubmit}>
          <TextField fullWidth label="Title" value={title} onChange={e=>setTitle(e.target.value)} error={!!errors.title} helperText={errors.title} sx={{ mb: 2 }} />
          <TextField fullWidth label="ISBN" value={isbn} onChange={e=>setIsbn(e.target.value)} error={!!errors.isbn} helperText={errors.isbn} sx={{ mb: 2 }} />
          <Button variant="contained" type="submit">Save</Button>
        </form>
      </Box>
    </Container>
  )
}
