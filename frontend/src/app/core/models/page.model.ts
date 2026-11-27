/** Respuesta paginada del backend (PageResponseDTO): content, page (desde 0), size, totalElements, totalPages. */
export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
