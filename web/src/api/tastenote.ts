import { apiClient, unwrap } from './client'
import type {
  CommentItem,
  NoteDetail,
  NoteSummary,
  NotificationItem,
  PageResponse,
  StoredObject,
  UserProfile,
  UserSummary
} from './types'

export interface AuthResponse {
  token: string
  user: UserSummary
}

export interface CreateNotePayload {
  title: string
  content: string
  city: string
  district?: string
  shop?: {
    name: string
    city: string
    district?: string
    address?: string
    averagePrice?: number
    rating?: number
  }
  images: Array<{
    imageUrl: string
    objectKey: string
    width?: number
    height?: number
  }>
  tags: string[]
}

export interface UpdateProfilePayload {
  nickname: string
  bio?: string | null
  avatarUrl?: string | null
  avatarObjectKey?: string | null
}

export function register(username: string, password: string, nickname: string) {
  return unwrap<AuthResponse>(apiClient.post('/api/auth/register', { username, password, nickname }))
}

export function login(username: string, password: string) {
  return unwrap<AuthResponse>(apiClient.post('/api/auth/login', { username, password }))
}

export function me() {
  return unwrap<UserSummary>(apiClient.get('/api/auth/me'))
}

export function updateProfile(payload: UpdateProfilePayload) {
  return unwrap<UserSummary>(apiClient.patch('/api/users/me', payload))
}

export function uploadImage(file: File, usage: 'avatar' | 'note') {
  const form = new FormData()
  form.append('file', file)
  form.append('usage', usage)
  return unwrap<StoredObject>(apiClient.post('/api/uploads/images', form))
}

export function createNote(payload: CreateNotePayload) {
  return unwrap<NoteDetail>(apiClient.post('/api/notes', payload))
}

export function listNotes(params: Record<string, string | number | undefined>) {
  return unwrap<PageResponse<NoteSummary>>(apiClient.get('/api/notes', { params }))
}

export function homeFeed(page = 1, size = 12) {
  return unwrap<PageResponse<NoteSummary>>(apiClient.get('/api/feed/home', { params: { page, size } }))
}

export function noteDetail(id: number) {
  return unwrap<NoteDetail>(apiClient.get(`/api/notes/${id}`))
}

export function likeNote(noteId: number) {
  return unwrap(apiClient.post(`/api/interactions/notes/${noteId}/like`))
}

export function unlikeNote(noteId: number) {
  return unwrap(apiClient.delete(`/api/interactions/notes/${noteId}/like`))
}

export function favoriteNote(noteId: number) {
  return unwrap(apiClient.post(`/api/interactions/notes/${noteId}/favorite`))
}

export function unfavoriteNote(noteId: number) {
  return unwrap(apiClient.delete(`/api/interactions/notes/${noteId}/favorite`))
}

export function listComments(noteId: number, parentId?: number) {
  return unwrap<PageResponse<CommentItem>>(apiClient.get(`/api/comments/notes/${noteId}`, { params: { parentId } }))
}

export function createComment(noteId: number, content: string, parentId?: number) {
  return unwrap<CommentItem>(apiClient.post(`/api/comments/notes/${noteId}`, { content, parentId }))
}

export function followUser(userId: number) {
  return unwrap(apiClient.post(`/api/follows/${userId}`))
}

export function unfollowUser(userId: number) {
  return unwrap(apiClient.delete(`/api/follows/${userId}`))
}

export function listFollowers(userId: number, page = 1, size = 50) {
  return unwrap<PageResponse<UserSummary>>(apiClient.get(`/api/follows/users/${userId}/followers`, { params: { page, size } }))
}

export function listFollowing(userId: number, page = 1, size = 50) {
  return unwrap<PageResponse<UserSummary>>(apiClient.get(`/api/follows/users/${userId}/following`, { params: { page, size } }))
}

export function userProfile(userId: number) {
  return unwrap<UserProfile>(apiClient.get(`/api/users/${userId}`))
}

export function notifications() {
  return unwrap<PageResponse<NotificationItem>>(apiClient.get('/api/notifications'))
}

export function unreadCount() {
  return unwrap<{ unreadCount: number }>(apiClient.get('/api/notifications/unread-count'))
}

export function markAllRead() {
  return unwrap<{ unreadCount: number }>(apiClient.patch('/api/notifications/read-all'))
}
