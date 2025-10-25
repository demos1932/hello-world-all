// dashboard.component.ts
import { Component, OnInit } from '@angular/core';
import { HmrcAuthService } from './hmrc-auth.service';

@Component({
    selector: 'app-dashboard',
    template: `
    <button (click)="connectToHmrc()" [disabled]="isConnecting">
      Connect to HMRC
    </button>
    <div *ngIf="isConnecting">Redirecting to HMRC...</div>
  `
})
export class DashboardComponent implements OnInit {
    isConnecting = false;

    constructor(private hmrcAuth: HmrcAuthService) {}

    ngOnInit() {
        // Check if HMRC is already connected (optional)
    }

    connectToHmrc() {
        this.isConnecting = true;
        this.hmrcAuth.startAuthorization().subscribe({
            next: (response) => {
                // Step 2: Redirect browser to HMRC (top-level navigation)
                window.location.href = response.authUrl;
            },
            error: (err) => {
                console.error('Failed to start HMRC auth', err);
                this.isConnecting = false;
                // Show error to user
            }
        });
    }
}