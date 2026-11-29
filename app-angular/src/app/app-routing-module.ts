import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import {Products} from './ui/products/products';
import {Customers} from './ui/customers/customers';
import {AuthGuard} from './guards/auth-guard';

const routes: Routes = [
  {path: "products", component: Products, canActivate :[AuthGuard], data : {roles:['ADMIN']}},
  {path: "customers", component: Customers,canActivate: [AuthGuard], data: { roles: ['USER'] }}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
