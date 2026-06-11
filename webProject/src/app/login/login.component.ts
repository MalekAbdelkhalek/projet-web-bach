import { Component } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { TokensService } from '../tokens.service';
import { UserService } from '../user.service';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { MatSnackBar } from '@angular/material/snack-bar';
import { UserInfoService } from '../user-info.service';
import { userInfo } from '../userInfo';
import { changePasswordForm } from '../changePasswordForm';


@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  showPassword = false;

  togglePasswordVisibility() {
    this.showPassword = !this.showPassword;
  }
  email: string = '';
	password: string = '';
	constructor(private userService:UserService, private http: HttpClient,private userinfoService:UserInfoService,
		private tokenSerivce: TokensService,private route: ActivatedRoute,private router: Router,private _snackBar: MatSnackBar){}

    accesstoken!:string;
    refreshtoken!:string;
  
    fail=false;
    /*public user!:userInfo;
    public findCurrentUser(): void {
      // Set the authorization header with the access token
      const headers = new HttpHeaders({
        Authorization: `Bearer ${this.accesstoken}`,
      });
      console.log(headers);
  
      this.userinfoService.findCurrentUser(headers)
        .subscribe(
          (response: userInfo) => {
            this.user = response;
            console.log('success');
            console.log(response);
          },
          (error: HttpErrorResponse) => {
            alert(error.message);
            console.log('not success');
          }
        );
        }*/
    error:string='';
    submitForm(email:string,password:string) {
      if(!email || !password){
        this.error='* Would you please all the fields *';
      }else{
        console.log('Email:', email);
        console.log('Password:', password);
        this.userService.login(email, password).subscribe(
          (response) => {
          if (response.msg==='well logged in'){
            this._snackBar.open('Well logged in ! Welcome to our plateform.', '', {
              duration: 3000,
              panelClass: 'custom-snackbar',
              });
          console.log('Authentication successful:', response);
          this.accesstoken = response.accessToken;
          this.refreshtoken = response.refreshToken;
          console.log("accessToken:", this.accesstoken);
          console.log("refreshToken:", this.refreshtoken);
          this.tokenSerivce.setAccessToken(this.accesstoken);
          this.tokenSerivce.setRefreshToken(this.refreshtoken);
    
          this.router.navigate(['home'])
          }else{
            this._snackBar.open("Failed to log in. Please check the information provided and try again", '', {
              duration: 3000,
              });
              this.error='* Email or password incorrect *';
              console.log('Authentication failed:', response);
          }
          
          },
          (error) => {
          // Authentication failed
          console.error('Authentication failed:', error);
          }
        );
      }
  

      }

  goToSignUp(){
		this.router.navigate(['/signup'])    
	}
  emailForgotten:string='';
  forgetPassword=false;
  loading=false;
  onClickForgetPassword(){
    this.forgetPassword=true;
  }
  onClickBackLogin(){
    this.forgetPassword=false;
  }
  mailSent=false;
  failEmail=false;
  onClickSubmit(){
    console.log('email Forgotten:', this.emailForgotten);
    this.loading=true;
    this.userService.forgetPassword(this.emailForgotten).subscribe(
      (response) => {
        this.loading=false;
        console.log(response);
        if(response==1){
          this.mailSent=true;
          this._snackBar.open('Mail sent successfully .', '', {
            duration: 3000,
            panelClass: 'custom-snackbar',
            });
        }else{
          this.failEmail=true;
          this._snackBar.open('wrong e-mail entered. ', '', {
            duration: 3000,
            panelClass: 'custom-snackbar',
            });
        }

      },
      (error) => {
        console.log('Authentication failed');      
      });
  }
  confirmed=false;
  public checkForgotten(): void {
    // Set the authorization header with the access token
  
    this.userService.checkForgotten(this.emailForgotten)
      .subscribe(
        (response: Boolean) => {
          console.log(response);
          if(response===false){
            this._snackBar.open('Please confirm your email before proceeding.', '', {
              duration: 3000,
              panelClass: 'custom-snackbar',
            });    
          }else{
            this.confirmed=true;          }
        },
        (error: HttpErrorResponse) => {
          alert(error.message);
          console.log('not success');
        }
      );
      }
  newPassword:string="";
  reNewPassword:string="";
  changePasswordForm!:changePasswordForm;
  errorPassword:string='';
  public ResetPassword(): void {
    if(!this.newPassword || !this.reNewPassword){
      this.errorPassword='* Would you please all the fields *';
    }
    else if(!(this.newPassword===this.reNewPassword)){
      this.errorPassword='* Passwords not matching *';
    }else if (this.newPassword.length < 7 || !this.isStrongPassword(this.newPassword)) {
      this.errorPassword = "* Password should have a minimum length of 7 characters and include at least one letter, one number, and one special character *";
    }
    else{
      this.changePasswordForm={
        currentPassword:'',
        newPassword:this.newPassword,
      }
    
        this.userService.changeUserPassword(this.emailForgotten,this.changePasswordForm)
          .subscribe(
            (response: Boolean) => {
              console.log(response);
                this._snackBar.open('Your password has been rested successfully.', '', {
                  duration: 3000,
                  panelClass: 'custom-snackbar',
                });    
                this.submitForm(this.emailForgotten,this.newPassword);
            },
            (error: HttpErrorResponse) => {
              alert(error.message);
              console.log('not success');
            }
          );
    }

      }


      isStrongPassword(password: string): boolean {
        // Password must have a minimum length of 7 characters
        // It must contain at least one letter, one number, and one special character
        const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[@$!%*#?&])[A-Za-z\d@$!%*#?&]{7,}$/;
        return passwordRegex.test(password);
      }

}