import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'
import { useEffect, useState } from 'react'
import api from '../services/api'

function AdminDashboard() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const [events, setEvents] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        const fetchEvents = async () => {
            try {
            const response = await api.get('/events/search')
            setEvents(response.data)
            } catch (err) {
            setError(err.response?.data?.message || 'Unable to load event statistics.')
            } finally {
            setLoading(false)
            }
        }

        fetchEvents()
        }, [])

        const upcomingEvents = events.filter(
        event => new Date(event.eventDate).getTime() > Date.now()
        ).length

        const totalSeats = events.reduce(
        (total, event) => total + event.totalSeats,
        0
        )

        const availableSeats = events.reduce(
        (total, event) => total + event.availableSeats,
        0
        )

    return (
        <div className="min-h-screen bg-slate-950 text-white">

        <nav className="border-b border-slate-800 px-6 py-5 flex justify-between items-center">
            <h1 className="text-2xl font-bold text-purple-400">
            Eventify Admin
            </h1>

            <div className="flex items-center gap-5">
            <span className="text-slate-300">
                Hello, {user?.name}
            </span>

            <button
                onClick={logout}
                className="bg-red-500/10 text-red-400 px-4 py-2 rounded-lg hover:bg-red-500/20"
            >
                Logout
            </button>
            </div>
        </nav>

        <main className="max-w-7xl mx-auto px-6 py-12">

            <h2 className="text-3xl font-bold mb-2">
            Admin Dashboard
            </h2>

            <p className="text-slate-400 mb-10">
            Manage events and monitor your event booking platform.
            </p>

            {error && (
                <p className="text-red-400 mb-5">{error}</p>
            )}

            <div className="grid md:grid-cols-3 gap-6 mb-10">

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
                <p className="text-slate-400 mb-2">Total Events</p>
                <h3 className="text-3xl font-bold">{loading ? '...' : events.length}</h3>
            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
                <p className="text-slate-400 mb-2">Upcoming Events</p>
                <h3 className="text-3xl font-bold">{loading ? '...' : upcomingEvents}</h3>
            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
                <p className="text-slate-400 text-sm">Total Seats</p>
                <h2 className="text-3xl font-bold mt-3">
                    {loading ? '...' : totalSeats}
                </h2>
            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
                <p className="text-slate-400 text-sm">Available Seats</p>
                <h2 className="text-3xl font-bold mt-3">
                    {loading ? '...' : availableSeats}
                </h2>
            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
                <p className="text-slate-400 mb-2">Admin Account</p>
                <h3 className="text-xl font-bold text-purple-400">Active</h3>
            </div>

            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-8">
            <h3 className="text-xl font-bold mb-3">
                Event Management
            </h3>

            <p className="text-slate-400 mb-5">
                Create events, update event details, manage seats and delete events.
            </p>

            <button
                onClick={() => navigate('/admin/events')}
                className="bg-purple-600 hover:bg-purple-700 px-6 py-3 rounded-xl font-semibold"
            >
                Manage Events
            </button>
            </div>

        </main>
        </div>
    )
}

export default AdminDashboard
