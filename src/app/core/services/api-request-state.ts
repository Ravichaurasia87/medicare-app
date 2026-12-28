import { HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, map, of, startWith } from 'rxjs';

export type ApiRequestState<T> =
  | { status: 'loading'; data?: T; error?: never }
  | { status: 'success'; data: T; error?: never }
  | { status: 'error'; data?: T; error: string };

export function withRequestState<T>(request: Observable<T>): Observable<ApiRequestState<T>> {
  return request.pipe(
    map((data): ApiRequestState<T> => ({ status: 'success', data })),
    startWith({ status: 'loading' } as ApiRequestState<T>),
    catchError((error: unknown) => of({ status: 'error', error: getApiErrorMessage(error) } as ApiRequestState<T>))
  );
}

export function getApiErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'The MediCare server could not be reached. Please try again shortly.';
    if (error.status === 401) return 'Please sign in to continue.';
    if (error.status === 403) return 'You do not have permission to do that.';
    if (error.status === 404) return 'The requested information could not be found.';
    return error.error?.detail || error.error?.message || 'We could not complete that request. Please try again.';
  }
  return 'Something went wrong. Please try again.';
}
