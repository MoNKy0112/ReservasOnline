import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterModule } from '@angular/router';
import { ResourceService } from '../../core/services/resource.service';
import { ResourceResponse } from '../../core/models/resource.models';

@Component({
  selector: 'app-resource-list',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, MatProgressSpinnerModule, RouterModule],
  templateUrl: './resource-list.component.html',
})
export class ResourceListComponent implements OnInit {
  private resourceService = inject(ResourceService);
  resources: ResourceResponse[] = [];
  loading = true;

  ngOnInit(): void {
    this.resourceService.getAll().subscribe({
      next: (res) => {
        this.resources = res;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }
}
