export interface ApiResponse<T> {
  success: boolean
  data: T
  message: string | null
}

export interface PageResponse<T> {
  items: T[]
  total: number
  page: number
  size: number
}

export interface UserSummary {
  id: number
  username: string
  nickname: string
  avatarUrl?: string | null
  avatarObjectKey?: string | null
  bio?: string | null
}

export interface UserProfile extends UserSummary {
  noteCount: number
  followerCount: number
  followingCount: number
  followedByMe: boolean
}

export interface StoredObject {
  url: string
  objectKey: string
  size: number
  contentType: string
}

export interface ShopResponse {
  id: number
  name: string
  city: string
  district?: string | null
  address?: string | null
  averagePrice?: number | null
  rating?: number | null
}

export interface NoteSummary {
  id: number
  title: string
  content: string
  coverUrl: string
  city: string
  district?: string | null
  author: UserSummary
  shop?: ShopResponse | null
  tags: string[]
  likeCount: number
  favoriteCount: number
  commentCount: number
  heatScore: number
  createdAt: string
}

export interface NoteImage {
  id: number
  imageUrl: string
  objectKey: string
  sortOrder: number
  width?: number | null
  height?: number | null
}

export interface NoteDetail extends NoteSummary {
  images: NoteImage[]
  liked: boolean
  favorited: boolean
  followedAuthor: boolean
}

export interface CommentItem {
  id: number
  noteId: number
  parentId?: number | null
  rootId?: number | null
  content: string
  author: UserSummary
  createdAt: string
  replies: CommentItem[]
}

export interface NotificationItem {
  id: number
  type: string
  bizId: number
  content: string
  read: boolean
  actor: UserSummary
  createdAt: string
}
