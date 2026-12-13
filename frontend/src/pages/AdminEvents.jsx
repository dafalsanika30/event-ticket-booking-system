
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../services/api'

function AdminEvents() {
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [formData, setFormData] = useState({
    eventCode: '',
    name: '',
    description: '',
    venue: '',
    category: '',
    eventDate: '',
    ticketPrice: '',
    totalSeats: '',
    })
  const [saving, setSaving] = useState(false)
  const [success, setSuccess] = useState('')
  const [seatAmounts, setSeatAmounts] = useState({})
  const [seatLoadingId, setSeatLoadingId] = useState(null)

  const fetchEvents = async () => {
    try {
      setError('')
      const response = await api.get('/events/search')
      setEvents(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to load events.'
      )
    } finally {
      setLoading(false)
    }
  }

  
  
  const handleSubmit = async (e) => {
      e.preventDefault()
      
      setSaving(true)
      setError('')
      setSuccess('')
      
      const payload = {
            ...formData,
            ticketPrice: Number(formData.ticketPrice),
            totalSeats: Number(formData.totalSeats),
        }
        
        try {
            if (editingId) {
                await api.put(`/events/${editingId}`, payload)
                setSuccess('Event updated successfully!')
            } else {
                await api.post('/events', payload)
                setSuccess('Event created successfully!')
            }
            
            setFormData({
                eventCode: '',
                name: '',
                description: '',
                venue: '',
                category: '',
                eventDate: '',
                ticketPrice: '',
                totalSeats: '',
            })
            
            setEditingId(null)
            setShowForm(false)

            await fetchEvents()
            
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to save event.'
            )
        } finally {
            setSaving(false)
        }
    }

    const handleAddSeats = async (eventId) => {
    const seats = Number(seatAmounts[eventId])

    if (!Number.isInteger(seats) || seats < 1) {
        setError('Please enter a valid number of seats.')
        return
    }

    setSeatLoadingId(eventId)
    setError('')
    setSuccess('')

    try {
        await api.post(`/events/${eventId}/add-seats`, { seats })

        setSuccess(`${seats} seats added successfully!`)

        setSeatAmounts(prev => ({
        ...prev,
        [eventId]: '',
        }))

        await fetchEvents()
    } catch (err) {
        setError(
        err.response?.data?.message || 'Unable to add seats.'
        )
    } finally {
        setSeatLoadingId(null)
    }
    }
    const handleDelete = async (eventId, eventName) => {
    const confirmed = window.confirm(
        `Are you sure you want to delete "${eventName}"?`
    )

    if (!confirmed) return

    setError('')
    setSuccess('')

    try {
        await api.delete(`/events/${eventId}`)

        setSuccess('Event deleted successfully!')
        await fetchEvents()
    } catch (err) {
        setError(
        err.response?.data?.message || 'Unable to delete event.'
        )
    }
    }
    
    const handleChange = (e) => {
    const { name, value } = e.target
  
      setFormData(prev => ({
          ...prev,
          [name]: value,
      }))
      }
    
  useEffect(() => {
    fetchEvents()
  }, [])

  return (
    <div className="min-h-screen bg-slate-950 text-white">

      <nav className="border-b border-slate-800 px-6 py-5 flex justify-between items-center">
        <Link
          to="/admin"
          className="text-2xl font-bold text-purple-400"
        >
          Eventify Admin
        </Link>

        <Link
          to="/admin"
          className="text-slate-300 hover:text-purple-400"
        >
          Dashboard
        </Link>
      </nav>

      <main className="max-w-7xl mx-auto px-6 py-12">

        <div className="flex flex-col sm:flex-row justify-between sm:items-center gap-5 mb-8">
            <div>
                <h1 className="text-3xl font-bold mb-2">
                Manage Events
                </h1>

                <p className="text-slate-400">
                View and manage all platform events.
                </p>
            </div>

            <button
                type="button"
                onClick={() => setShowForm(!showForm)}
                className="bg-purple-600 hover:bg-purple-700 px-6 py-3 rounded-xl font-semibold"
            >
                {showForm ? 'Close Form' : '+ Add New Event'}
            </button>
            </div>

        {error && (
          <p className="text-red-400 mb-5">{error}</p>
        )}


        {success && (
        <p className="text-green-400 mb-5">{success}</p>
        )}

        
        {showForm && (
        <form
            onSubmit={handleSubmit}
            className="bg-slate-900 border border-slate-800 rounded-2xl p-6 mb-8"
        >
            <h2 className="text-2xl font-bold mb-6">
                {editingId ? 'Edit Event' : 'Create New Event'}
            </h2>

            <div className="grid md:grid-cols-2 gap-5">
            <input name="eventCode" value={formData.eventCode} onChange={handleChange} placeholder="Event Code" required maxLength={50} className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />

            <input name="name" value={formData.name} onChange={handleChange} placeholder="Event Name" required maxLength={150} className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />

            <input name="venue" value={formData.venue} onChange={handleChange} placeholder="Venue" required maxLength={150} className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />

            <select name="category" value={formData.category} onChange={handleChange} required className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3">
                <option value="">Select Category</option>
                <option value="Music">Music</option>
                <option value="Sports">Sports</option>
                <option value="Technology">Technology</option>
                <option value="Education">Education</option>
                <option value="Entertainment">Entertainment</option>
            </select>

            <input name="eventDate" type="datetime-local" value={formData.eventDate} onChange={handleChange} required className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />

            <input name="ticketPrice" type="number" min="0.01" step="0.01" value={formData.ticketPrice} onChange={handleChange} placeholder="Ticket Price (₹)" required className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />

            <input name="totalSeats" type="number" min="1" step="1" value={formData.totalSeats} onChange={handleChange} placeholder="Total Seats" required disabled={editingId!==null} className="bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />
            </div>

            <textarea name="description" value={formData.description} onChange={handleChange} placeholder="Event Description (optional)" rows="4" className="w-full mt-5 bg-slate-800 border border-slate-700 rounded-lg px-4 py-3" />

            <button type="submit" disabled={saving} className="mt-6 bg-purple-600 hover:bg-purple-700 disabled:opacity-50 px-6 py-3 rounded-xl font-semibold">
            {saving
                ? 'Saving...'
                : editingId
                    ? 'Save Changes'
                    : 'Create Event'}
            </button>

            
            
        </form>
        )}



        {loading ? (
          <p className="text-slate-400">Loading events...</p>
        ) : events.length === 0 ? (
          <p className="text-slate-400">No events available.</p>
        ) : (
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">

            {events.map((event) => (
              <div
                key={event.id}
                className="bg-slate-900 border border-slate-800 rounded-2xl p-6"
              >
                <span className="text-purple-400 text-sm">
                  {event.category}
                </span>

                <h2 className="text-xl font-bold mt-3 mb-2">
                  {event.name}
                </h2>

                <p className="text-slate-400 text-sm mb-2">
                  {event.venue}
                </p>

                <p className="text-slate-400 text-sm mt-2">
                    {event.description || 'No description available.'}
                </p>

                <p className="text-slate-400 text-sm mt-2">
                    <span className="text-purple-400">Date:</span>{' '}
                    {new Date(event.eventDate).toLocaleDateString('en-GB')}
                </p>

                <p className="text-slate-400 text-sm">
                    <span className="text-purple-400">Time:</span>{' '}
                    {new Date(event.eventDate).toLocaleTimeString('en-IN', {
                        hour: '2-digit',
                        minute: '2-digit',
                        hour12: true,
                    })}
                </p>

                <div className="border-t border-slate-800 pt-4 space-y-2">
                  <p>Ticket Price: ₹{event.ticketPrice}</p>
                  <p>Total Seats: {event.totalSeats}</p>
                  <p>Available Seats: {event.availableSeats}</p>
                </div>

                <button
                    type="button"
                    onClick={() => {
                        setEditingId(event.id)

                        setFormData({
                        eventCode: event.eventCode,
                        name: event.name,
                        description: event.description || '',
                        venue: event.venue,
                        category: event.category,
                        eventDate: event.eventDate.slice(0, 16),
                        ticketPrice: event.ticketPrice,
                        totalSeats: event.totalSeats,
                        })

                        setShowForm(true)
                        setSuccess('')
                        setError('')
                    }}
                    className="w-full mt-5 bg-blue-600 hover:bg-blue-700 px-5 py-3 rounded-lg font-semibold"
                    >
                    Edit Event
                    </button>

                    <div className="mt-4 space-y-3">
                        <div className="flex gap-2">
                            <input
                            type="number"
                            min="1"
                            step="1"
                            placeholder="Additional seats"
                            value={seatAmounts[event.id] || ''}
                            onChange={(e) =>
                                setSeatAmounts(prev => ({
                                ...prev,
                                [event.id]: e.target.value,
                                }))
                            }
                            className="w-full min-w-0 bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-white"
                            />

                            <button
                            type="button"
                            onClick={() => handleAddSeats(event.id)}
                            disabled={seatLoadingId === event.id}
                            className="bg-purple-600 hover:bg-purple-700 disabled:opacity-50 px-4 py-2 rounded-lg font-semibold whitespace-nowrap"
                            >
                            {seatLoadingId === event.id ? 'Adding...' : 'Add Seats'}
                            </button>
                        </div>

                        <button
                            type="button"
                            onClick={() => handleDelete(event.id, event.name)}
                            className="w-full bg-red-600 hover:bg-red-700 px-5 py-3 rounded-lg font-semibold"
                        >
                            Delete Event
                        </button>
                        </div>
                    </div>
              
            ))}

          </div>
        )}

      </main>
    </div>
  )
}

export default AdminEvents
