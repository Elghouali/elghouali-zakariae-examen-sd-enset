import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './banking.component.html'
})
export class BankingComponent implements OnInit {

  private http = inject(HttpClient);
  private api = '/api';

  page = 'beneficiaries';
  beneficiaries = signal<any[]>([]);
  transfers = signal<any[]>([]);
  error = signal('');
  success = signal('');
  loading = signal(false);

  beneficiary = {
    firstName: '',
    lastName: '',
    rib: '',
    personType: 'PHYSICAL'
  };

  transfer = {
    beneficiaryId: '',
    sourceRib: '',
    amount: 1500,
    description: '',
    type: 'NORMAL'
  };

  message = '';
  messages = signal<{role: string; content: string}[]>([]);

  ngOnInit() {
    this.refresh();
  }

  fail(e: any) {
    this.error.set(e.error?.message || e.message || 'Request failed');
    this.loading.set(false);
  }

  refresh() {
    this.error.set('');

    this.http.get<any[]>(this.api + '/beneficiaries').subscribe({
      next: data => this.beneficiaries.set(data),
      error: e => this.fail(e)
    });

    this.http.get<any[]>(this.api + '/transfers').subscribe({
      next: data => this.transfers.set(data),
      error: e => this.fail(e)
    });
  }

  addBeneficiary() {
    this.error.set('');
    this.success.set('');

    this.http.post(this.api + '/beneficiaries', this.beneficiary)
      .subscribe({
        next: () => {
          this.success.set('Beneficiary created successfully');
          this.refresh();
        },
        error: e => this.fail(e)
      });
  }

  addTransfer() {
    this.error.set('');
    this.success.set('');

    const body = {
      ...this.transfer,
      date: new Date().toISOString()
    };

    this.http.post(this.api + '/transfers', body).subscribe({
      next: () => {
        this.success.set('Transfer created successfully');
        this.refresh();
      },
      error: e => this.fail(e)
    });
  }

  updateStatus(id: string, status: string) {
    this.error.set('');
    this.success.set('');

    this.http.patch(
      this.api + '/transfers/' + id + '/status',
      { status, newStatus: status }
    ).subscribe({
      next: () => {
        this.success.set('Transfer status updated');
        this.refresh();
      },
      error: e => this.fail(e)
    });
  }

  send() {
    const message = this.message.trim();
    if (!message || this.loading()) return;

    this.messages.update(m => [...m, {
      role: 'You',
      content: message
    }]);

    this.message = '';
    this.loading.set(true);
    this.error.set('');

    this.http.post<{response: string}>(
      this.api + '/chat',
      { message }
    ).subscribe({
      next: data => {
        this.messages.update(m => [...m, {
          role: 'Banking Assistant',
          content: data.response
        }]);
        this.loading.set(false);
      },
      error: e => this.fail(e)
    });
  }
}
