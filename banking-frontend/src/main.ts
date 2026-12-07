import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { BankingComponent } from './app/banking.component';

bootstrapApplication(BankingComponent, {
  providers: [provideHttpClient()]
}).catch(console.error);
