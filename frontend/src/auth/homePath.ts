import type { Role } from '../types';

/** Стартовая страница для каждой роли. */
export const homePath = (role: Role | undefined) => {
  switch (role) {
    case 'HEAD':
      return '/dashboard';
    case 'MANAGER':
      return '/kpi';
    case 'ADMIN':
      return '/users';
    default:
      return '/login';
  }
};
