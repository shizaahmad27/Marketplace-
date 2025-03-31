import api from "@/services/baseService.ts";
import { AxiosError } from "axios";

interface User {
  email: string;
  password: string;
}

class UserService {
  // Registrere en ny bruker
  async register(user: User): Promise<any> {
    try {
      const response = await api.post('/register', user);
      return response.data; // Returner responsen fra backend
    } catch (error) {
      if (error instanceof AxiosError) {
        console.error('Error during registration:', error.response?.data);
        throw error.response?.data?.message || "Registrering feilet";
      }
    }
  }

  // Logge inn en bruker
  async login(email: string, password: string): Promise<any> {
    try {
      const response = await api.post('/login', { email, password });
      return response.data; // Returner token eller brukerdata
    } catch (error) {
      if (error instanceof AxiosError) {
        console.error('Error during login:', error.response?.data);
        throw error.response?.data?.message || "Innlogging feilet";
      }
    }
  }

  // Hente brukerens profil
  async getUserProfile(token: string): Promise<any> {
    try {
      const response = await api.get('/profile', {
        headers: {
          Authorization: `Bearer ${token}`, // Send token for autentisering
        },
      });
      return response.data;
    } catch (error) {
      if (error instanceof AxiosError) {
        console.error('Error fetching user profile:', error.response?.data);
        throw error.response?.data?.message || "Henting av profil feilet";
      }
    }
  }

  // Oppdater brukerens profil
  async updateUserProfile(updatedUserData: User): Promise<any> {
    const token = localStorage.getItem('authToken');

    if (!token) {
      throw new Error('Brukeren er ikke autentisert');
    }

    try {
      const response = await api.put('/profile', updatedUserData, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      return response.data;
    } catch (error) {
      if (error instanceof AxiosError) {
        console.error('Error updating profile:', error);
        throw error.response?.data?.message || "Oppdatering av profil feilet";
      }
    }
  }

  // Logge ut bruker
  logout(): void {
    localStorage.removeItem('authToken'); // Fjern token fra localStorage
    // Eventuelt utfør andre oppryddingstiltak her
  }
}

export default new UserService();
