
import { useEffect, useState } from 'react'
import api from '../services/api'
import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'

function Events() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('')
  const [venue, setVenue] = useState('')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [bookingQuantities, setBookingQuantities] = useState({})
  const [bookingLoadingId, setBookingLoadingId] = useState(null)
  const [bookingFeedback, setBookingFeedback] = useState({})
  const [refreshKey, setRefreshKey] = useState(0)
  
    useEffect(() => {
    const controller = new AbortController()

    const timer = setTimeout(async () => {
        if (refreshKey === 0) {
            setLoading(true)
        }
        setError('')

        try {
        const response = await api.get('/events/search', {
            params: {
                name: search.trim() || undefined,
                category: category || undefined,
                venue: venue.trim() || undefined,
                minPrice: minPrice !== '' ? minPrice : undefined,
                maxPrice: maxPrice !== '' ? maxPrice : undefined,
                startDate: startDate
                    ? `${startDate}T00:00:00`
                    : undefined,

                endDate: endDate
                    ? `${endDate}T23:59:59`
                    : undefined,
            },
            signal: controller.signal,
        })

        setEvents(response.data)
        } catch (err) {
        if (err.name !== 'CanceledError') {
            setError(
            err.response?.data?.message || 'Unable to load events.'
            )
        }
        } finally {
        if (!controller.signal.aborted) {
            setLoading(false)
        }
        }
    }, 400)

        return () => {
            clearTimeout(timer)
            controller.abort()
        }
    }, [search, category, venue, minPrice, maxPrice,startDate,endDate,refreshKey])

    const handleBook = async (event) => {
    const tickets = Number(bookingQuantities[event.id] || 1)

    if (!Number.isInteger(tickets) || tickets < 1) {
        setBookingFeedback(prev => ({
        ...prev,
        [event.id]: { type: 'error', message: 'Please select at least 1 ticket.' }
        }))
        return
    }

    if (tickets > event.availableSeats) {
        setBookingFeedback(prev => ({
        ...prev,
        [event.id]: { type: 'error', message: 'Not enough seats available.' }
        }))
        return
    }

    setBookingLoadingId(event.id)

    setBookingFeedback(prev => ({
        ...prev,
        [event.id]: null
    }))

    try {
        await api.post(`/events/${event.id}/book`, {
        tickets: tickets
        })

        setBookingFeedback(prev => ({
        ...prev,
        [event.id]: {
            type: 'success',
            message: `${tickets} ticket(s) booked successfully!`
        }
        }))

        setRefreshKey(prev => prev + 1)

    } catch (err) {
        setBookingFeedback(prev => ({
        ...prev,
        [event.id]: {
            type: 'error',
            message: err.response?.data?.message || 'Unable to book tickets.'
        }
        }))
    } finally {
        setBookingLoadingId(null)
    }
    }

  

  return (
    <div className="min-h-screen bg-slate-950 text-white">

      <nav className="border-b border-slate-800 px-6 py-5 flex justify-between items-center">
        <h1 className="text-2xl font-bold text-purple-400">
          Eventify
        </h1>

        <div className="flex items-center gap-5">
          <span className="text-slate-300">
            Hello, {user?.name}
          </span>

          <button
            onClick={() => navigate('/bookings')}
            className="text-slate-300 hover:text-white transition"
            >
            My Bookings
          </button>

          <button
            onClick={logout}
            className="bg-red-500/10 text-red-400 px-4 py-2 rounded-lg hover:bg-red-500/20"
          >
            Logout
          </button>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-6 py-12">

        <section className="mb-10">
          <p className="text-purple-400 font-medium mb-3">
            DISCOVER EXPERIENCES
          </p>

          <h2 className="text-4xl md:text-5xl font-bold mb-4">
            Find Your Next
            <span className="text-purple-400"> Experience.</span>
          </h2>

          <p className="text-slate-400 text-lg">
            Explore events, discover new interests and book your tickets.
          </p>
        </section>

        
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 mb-8">

            <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search event name..."
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            />

            <input
                type="text"
                value={venue}
                onChange={(e) => setVenue(e.target.value)}
                placeholder="Filter by venue..."
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            />

            <select
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            >
                <option value="">All Categories</option>
                <option value="Music">Music</option>
                <option value="Sports">Sports</option>
                <option value="Technology">Technology</option>
                <option value="Education">Education</option>
                <option value="Entertainment">Entertainment</option>
            </select>

            <input
                type="number"
                min="0"
                value={minPrice}
                onChange={(e) => setMinPrice(e.target.value)}
                placeholder="Minimum price (₹)"
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            />

            <input
                type="number"
                min="0"
                value={maxPrice}
                onChange={(e) => setMaxPrice(e.target.value)}
                placeholder="Maximum price (₹)"
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            />
            <input
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            />

            <input
                type="date"
                value={endDate}
                min={startDate || undefined}
                onChange={(e) => setEndDate(e.target.value)}
                className="bg-slate-900 border border-slate-700 rounded-xl px-5 py-4 outline-none focus:border-purple-500"
            />

        </div>


        {loading && (
          <p className="text-slate-400">Loading events...</p>
        )}

        {error && (
          <p className="text-red-400">{error}</p>
        )}

        {!loading && !error && (
          <>
            <h3 className="text-2xl font-semibold mb-6">
              Upcoming Events ({events.length})
            </h3>

            {events.length === 0 ? (
              <p className="text-slate-400">
                No events found.
              </p>
            ) : (
              <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">

                {events.map((event) => (
                  <div
                    key={event.id}
                    className="bg-slate-900 border border-slate-800 rounded-2xl p-6 hover:border-purple-500 transition"
                  >
                    <span className="text-purple-400 text-sm font-medium">
                      {event.category}
                    </span>

                    <h4 className="text-xl font-bold mt-3 mb-2">
                      {event.name}
                    </h4>

                    <p className="text-slate-400 text-sm mb-2">
                      {event.venue}
                    </p>

                    <p className="text-slate-400 text-sm mt-2">
                     {event.description || 'No description available.'}
                    </p>

                    <div className="mt-3 space-y-1">
                    <p className="text-slate-400 text-sm">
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
                    </div>

                    <div className="flex justify-between items-center border-t border-slate-800 pt-4">
                      <span className="text-lg font-bold">
                        ₹{event.ticketPrice}
                      </span>

                      <span className="text-sm text-slate-400">
                        {event.availableSeats} seats left
                      </span>
                    </div>

                    {/* Ticket Quantity */}
                    <div className="mt-5">
                        <label className="block text-sm text-slate-400 mb-2">
                            Number of tickets
                        </label>

                        <input
                            type="number"
                            min="1"
                            max={event.availableSeats}
                            value={bookingQuantities[event.id] || 1}
                            disabled={
                            event.availableSeats === 0 ||
                            new Date(event.eventDate).getTime() <= Date.now()
                            }
                            onChange={(e) => {
                            setBookingQuantities(prev => ({
                                ...prev,
                                [event.id]: e.target.value
                            }))
                            }}
                            className="w-full bg-slate-800 border border-slate-700 rounded-lg px-4 py-3 outline-none focus:border-purple-500 disabled:opacity-50"
                        />
                    </div>

                    {/* Booking Feedback */}
                    {bookingFeedback[event.id] && (
                    <p className={`text-sm mt-3 ${
                        bookingFeedback[event.id].type === 'success'
                        ? 'text-green-400'
                        : 'text-red-400'
                    }`}>
                        {bookingFeedback[event.id].message}
                    </p>
                    )}

                    {/* Book Button */}
                    <button
                    type="button"
                    onClick={() => handleBook(event)}
                    disabled={
                        event.availableSeats === 0 ||
                        new Date(event.eventDate).getTime() <= Date.now() ||
                        bookingLoadingId === event.id
                    }
                    className="w-full mt-4 bg-purple-600 hover:bg-purple-700 disabled:bg-slate-700 disabled:text-slate-400 disabled:cursor-not-allowed text-white font-semibold py-3 rounded-xl transition"
                    >
                    {bookingLoadingId === event.id
                        ? 'Booking...'
                        : event.availableSeats === 0
                        ? 'Sold Out'
                        : new Date(event.eventDate).getTime() <= Date.now()
                            ? 'Event Started'
                            : 'Book Tickets'
                    }
                    </button>

                  </div>
                ))}

              </div>
            )}
          </>
        )}

      </main>
    </div>
  )
}

export default Events
