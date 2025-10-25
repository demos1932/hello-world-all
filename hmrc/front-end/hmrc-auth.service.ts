// hmrc-auth.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class HmrcAuthService {
    private readonly API_URL = 'https://your-backend.com/api/hmrc';

    constructor(private http: HttpClient) {}

    // Step 1: Request authorization URL from backend
    startAuthorization(): Observable<{ authUrl: string }> {
        const headers = new HttpHeaders({
            'Authorization': `Bearer ${this.getAuthToken()}` // Your existing auth token
        });
        return this.http.post<{ authUrl: string }>(`${this.API_URL}/start-auth`, {}, { headers });
    }

    // Helper to get token from your auth service
    private getAuthToken(): string {
        // e.g., return localStorage.getItem('access_token')!;
        return 'your-jwt-token';
    }
}